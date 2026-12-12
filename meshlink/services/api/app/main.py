import base64, hashlib, hmac, secrets, uuid
from datetime import datetime, timezone, timedelta
from typing import Annotated, Literal
from fastapi import Depends, FastAPI, HTTPException, Header, Query
from pydantic import BaseModel, Field, field_validator, model_validator
from sqlalchemy import func, select
from sqlalchemy.orm import Session
from .config import settings
from .db import db
from . import models as m

app = FastAPI(title="MeshLink optional API", version="0.1.0", description="Optional organisation service. Server receipt storage does not prove destination delivery or real-world assistance.")

def digest(token: str) -> str: return hashlib.sha256(token.encode()).hexdigest()
def token() -> str: return secrets.token_urlsafe(32)
def fail(code=403, message="Permission denied"): raise HTTPException(code, message)
def utc(value: datetime) -> datetime: return value.replace(tzinfo=timezone.utc) if value.tzinfo is None else value.astimezone(timezone.utc)

def principal(authorization: Annotated[str | None, Header()] = None, session: Session = Depends(db)) -> m.AccessKey:
    raw = authorization.removeprefix("Bearer ") if authorization and authorization.startswith("Bearer ") else ""
    if not raw: fail(401, "Bearer token required")
    key = session.scalar(select(m.AccessKey).where(m.AccessKey.token_hash == digest(raw), m.AccessKey.revoked == False))
    if not key: fail(401, "Invalid token")
    return key

def require(key: m.AccessKey, *roles: str):
    if key.role not in roles: fail()

def record(session: Session, key: m.AccessKey, action: str, object_id: str):
    session.add(m.Audit(org_id=key.org_id, actor_key_id=key.id, action=action, object_id=object_id))

class Bootstrap(BaseModel):
    name: str = Field(min_length=2, max_length=120)
class BootstrapResult(BaseModel): org_id: str; admin_token: str
@app.post("/v1/bootstrap", response_model=BootstrapResult, status_code=201)
def bootstrap(body: Bootstrap, x_bootstrap_token: Annotated[str | None, Header()] = None, session: Session = Depends(db)):
    secret = settings().bootstrap_token
    if not secret or not x_bootstrap_token or not hmac.compare_digest(secret, x_bootstrap_token): fail(403)
    if session.scalar(select(func.count()).select_from(m.Organisation)) > 0: fail(409, "Already initialized")
    org = m.Organisation(name=body.name); session.add(org); session.flush()
    raw = token(); key = m.AccessKey(org_id=org.id, label="Initial administrator", role="admin", token_hash=digest(raw))
    session.add(key); session.flush(); record(session, key, "bootstrap", org.id); session.commit()
    return BootstrapResult(org_id=org.id, admin_token=raw)

class KeyInput(BaseModel):
    label: str = Field(min_length=2, max_length=80)
    role: Literal["admin", "manager", "viewer", "device"]
    device_id: uuid.UUID | None = None
class KeyResult(BaseModel): id: str; token: str
@app.post("/v1/access-keys", response_model=KeyResult, status_code=201)
def create_key(body: KeyInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    if (body.role == "device") != (body.device_id is not None): fail(422, "Device role requires a registered device; other roles cannot bind one")
    if body.device_id:
        device = session.get(m.Device, str(body.device_id))
        if not device or device.org_id != key.org_id: fail(404, "Device not found")
    raw = token(); new = m.AccessKey(org_id=key.org_id, label=body.label, role=body.role, device_id=str(body.device_id) if body.device_id else None, token_hash=digest(raw))
    session.add(new); session.flush(); record(session, key, "access_key.created", new.id); session.commit()
    return KeyResult(id=new.id, token=raw)
@app.get("/v1/access-keys")
def list_keys(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    return [{"id": x.id, "label": x.label, "role": x.role, "device_id": x.device_id, "revoked": x.revoked, "created_at": x.created_at} for x in session.scalars(select(m.AccessKey).where(m.AccessKey.org_id == key.org_id).order_by(m.AccessKey.created_at.desc())).all()]
@app.delete("/v1/access-keys/{key_id}", status_code=204)
def revoke_key(key_id: str, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    if key.id == key_id: fail(409, "Cannot revoke current key")
    target = session.get(m.AccessKey, key_id)
    if not target or target.org_id != key.org_id: fail(404, "Key not found")
    target.revoked = True; record(session, key, "access_key.revoked", key_id); session.commit()

class DeviceInput(BaseModel):
    label: str = Field(min_length=2, max_length=80)
    public_key_fingerprint: str = Field(pattern=r"^[a-fA-F0-9]{64}$")
@app.post("/v1/devices", status_code=201)
def register_device(body: DeviceInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager")
    fingerprint = body.public_key_fingerprint.lower()
    if session.scalar(select(m.Device.id).where(m.Device.org_id == key.org_id, m.Device.public_key_fingerprint == fingerprint)): fail(409, "Already registered")
    item = m.Device(org_id=key.org_id, label=body.label, public_key_fingerprint=fingerprint)
    session.add(item); session.flush(); record(session, key, "device.registered", item.id); session.commit()
    return {"id": item.id, "label": item.label, "public_key_fingerprint": fingerprint}
@app.get("/v1/devices")
def devices(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager", "viewer")
    return [{"id": x.id, "label": x.label, "public_key_fingerprint": x.public_key_fingerprint} for x in session.scalars(select(m.Device).where(m.Device.org_id == key.org_id).order_by(m.Device.created_at.desc())).all()]

class EnvelopeInput(BaseModel):
    id: uuid.UUID
    sender_device_id: uuid.UUID
    recipient_fingerprint: str = Field(pattern=r"^[a-fA-F0-9]{64}$")
    ciphertext_b64: str = Field(min_length=32, max_length=90000)
    expires_at: datetime
    @field_validator("expires_at")
    @classmethod
    def timezone_required(cls, value):
        if value.utcoffset() is None: raise ValueError("Timezone required")
        return value
    @field_validator("ciphertext_b64")
    @classmethod
    def valid_ciphertext(cls, value):
        try: raw = base64.b64decode(value, validate=True)
        except Exception: raise ValueError("Invalid base64 ciphertext")
        if not 32 <= len(raw) <= 65536: raise ValueError("Ciphertext size")
        return value
@app.post("/v1/sync/envelopes", status_code=201)
def upload_envelope(body: EnvelopeInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "device")
    device = session.get(m.Device, str(body.sender_device_id))
    if not device or device.org_id != key.org_id or device.id != key.device_id: fail()
    if not session.scalar(select(m.Device.id).where(m.Device.org_id == key.org_id, m.Device.public_key_fingerprint == body.recipient_fingerprint.lower())): fail(404, "Recipient device not registered")
    if body.expires_at.astimezone(timezone.utc) <= datetime.now(timezone.utc) or body.expires_at.astimezone(timezone.utc) > datetime.now(timezone.utc) + timedelta(hours=25): fail(422, "Invalid expiry")
    if session.get(m.Envelope, str(body.id)): fail(409, "Envelope ID already stored")
    item = m.Envelope(id=str(body.id), org_id=key.org_id, sender_device_id=device.id, recipient_fingerprint=body.recipient_fingerprint.lower(), ciphertext=base64.b64decode(body.ciphertext_b64), expires_at=body.expires_at)
    session.add(item); session.flush(); record(session, key, "envelope.stored", item.id); session.commit()
    return {"id": item.id, "status": "stored_on_server"}
@app.get("/v1/sync/envelopes")
def download_envelopes(device_id: uuid.UUID, limit: int = Query(50, ge=1, le=100), session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "device")
    device = session.get(m.Device, str(device_id))
    if not device or device.org_id != key.org_id or device.id != key.device_id: fail()
    items = session.scalars(select(m.Envelope).where(m.Envelope.org_id == key.org_id, m.Envelope.recipient_fingerprint == device.public_key_fingerprint, m.Envelope.expires_at > datetime.now(timezone.utc)).limit(limit)).all()
    return [{"id": x.id, "ciphertext_b64": base64.b64encode(x.ciphertext).decode(), "expires_at": x.expires_at} for x in items]
class ReceiptInput(BaseModel):
    id: uuid.UUID
    envelope_id: uuid.UUID
    signed_payload_b64: str = Field(min_length=32, max_length=16000)
@app.post("/v1/sync/receipts", status_code=201)
def upload_receipt(body: ReceiptInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "device")
    envelope = session.get(m.Envelope, str(body.envelope_id))
    if not envelope or envelope.org_id != key.org_id: fail(404, "Envelope not found")
    device = session.get(m.Device, key.device_id)
    if not device or device.public_key_fingerprint != envelope.recipient_fingerprint: fail()
    try: payload = base64.b64decode(body.signed_payload_b64, validate=True)
    except Exception: fail(422, "Invalid receipt")
    if not 32 <= len(payload) <= 8192: fail(422, "Receipt size")
    if session.get(m.Receipt, str(body.id)): fail(409, "Receipt ID already stored")
    item = m.Receipt(id=str(body.id), org_id=key.org_id, envelope_id=envelope.id, signed_payload=payload)
    session.add(item); session.flush(); record(session, key, "receipt.stored_unverified", item.id); session.commit()
    return {"id": item.id, "status": "stored_unverified"}
@app.get("/v1/sync/receipts")
def receipts(envelope_id: uuid.UUID, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "device")
    envelope = session.get(m.Envelope, str(envelope_id))
    if not envelope or envelope.org_id != key.org_id: fail(404, "Envelope not found")
    if envelope.sender_device_id != key.device_id: fail()
    return [{"id": x.id, "signed_payload_b64": base64.b64encode(x.signed_payload).decode()} for x in session.scalars(select(m.Receipt).where(m.Receipt.envelope_id == envelope.id)).all()]

class RequestInput(BaseModel):
    category: Literal["communication", "water", "food", "shelter", "accessibility", "transport", "other"]
    summary: str = Field(min_length=3, max_length=240)
    expires_at: datetime
    @field_validator("expires_at")
    @classmethod
    def timezone_required(cls, value):
        if value.utcoffset() is None: raise ValueError("Timezone required")
        return value
@app.get("/v1/assistance")
def assistance(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager", "viewer")
    return [{"id": x.id, "category": x.category, "summary": x.summary, "state": "expired" if x.state not in ("resolved", "cancelled") and utc(x.expires_at) <= datetime.now(timezone.utc) else x.state, "source": x.source, "created_at": x.created_at, "expires_at": x.expires_at} for x in session.scalars(select(m.AssistanceRequest).where(m.AssistanceRequest.org_id == key.org_id).order_by(m.AssistanceRequest.created_at.desc())).all()]
@app.post("/v1/assistance", status_code=201)
def create_request(body: RequestInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager")
    if body.expires_at.astimezone(timezone.utc) <= datetime.now(timezone.utc): fail(422, "Expired")
    item = m.AssistanceRequest(org_id=key.org_id, category=body.category, summary=body.summary, expires_at=body.expires_at)
    session.add(item); session.flush(); record(session, key, "assistance.recorded", item.id); session.commit()
    return {"id": item.id, "state": item.state, "source": item.source}
class StateInput(BaseModel): state: Literal["acknowledged", "in_progress", "resolved", "cancelled"]
@app.patch("/v1/assistance/{request_id}")
def update_request(request_id: uuid.UUID, body: StateInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager")
    item = session.get(m.AssistanceRequest, str(request_id))
    if not item or item.org_id != key.org_id: fail(404, "Request not found")
    if item.state in ("resolved", "cancelled"): fail(409, "Terminal request")
    if utc(item.expires_at) <= datetime.now(timezone.utc): fail(409, "Request expired")
    item.state = body.state; record(session, key, "assistance." + body.state, item.id); session.commit()
    return {"id": item.id, "state": item.state}

class ResourceInput(BaseModel):
    title: str = Field(min_length=2, max_length=120)
    description: str = Field(default="", max_length=2000)
    latitude: float | None = Field(default=None, ge=-90, le=90)
    longitude: float | None = Field(default=None, ge=-180, le=180)
    observed_at: datetime | None = None
    @model_validator(mode="after")
    def coords_together(self):
        if (self.latitude is None) != (self.longitude is None): raise ValueError("Both coordinates required")
        return self
@app.get("/v1/resources")
def resources(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager", "viewer")
    return [{"id": x.id, "title": x.title, "description": x.description, "latitude": x.latitude, "longitude": x.longitude, "verified": x.verified, "observed_at": x.observed_at} for x in session.scalars(select(m.Resource).where(m.Resource.org_id == key.org_id)).all()]
@app.post("/v1/resources", status_code=201)
def create_resource(body: ResourceInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager")
    item = m.Resource(org_id=key.org_id, **body.model_dump(), verified=False)
    session.add(item); session.flush(); record(session, key, "resource.recorded_unverified", item.id); session.commit()
    return {"id": item.id, "verified": False}
@app.post("/v1/resources/{resource_id}/verify")
def verify_resource(resource_id: uuid.UUID, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    item = session.get(m.Resource, str(resource_id))
    if not item or item.org_id != key.org_id: fail(404, "Resource not found")
    if item.observed_at is None: fail(409, "Observation time required")
    item.verified = True; record(session, key, "resource.verified_by_org", item.id); session.commit()
    return {"id": item.id, "verified": True, "scope": "organisation_review"}

class AnnouncementInput(BaseModel):
    title: str = Field(min_length=3, max_length=120)
    body: str = Field(min_length=3, max_length=4000)
@app.get("/v1/announcements")
def announcements(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager", "viewer")
    return [{"id": x.id, "title": x.title, "body": x.body, "active": x.active, "created_at": x.created_at} for x in session.scalars(select(m.Announcement).where(m.Announcement.org_id == key.org_id)).all()]
@app.post("/v1/announcements", status_code=201)
def create_announcement(body: AnnouncementInput, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager")
    item = m.Announcement(org_id=key.org_id, **body.model_dump())
    session.add(item); session.flush(); record(session, key, "announcement.drafted", item.id); session.commit()
    return {"id": item.id, "active": False}
@app.post("/v1/announcements/{announcement_id}/publish")
def publish_announcement(announcement_id: uuid.UUID, session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    item = session.get(m.Announcement, str(announcement_id))
    if not item or item.org_id != key.org_id: fail(404, "Announcement not found")
    item.active = True; record(session, key, "announcement.published_by_org", item.id); session.commit()
    return {"id": item.id, "active": True, "scope": "organisation"}
@app.get("/v1/audit")
def audit(limit: int = Query(50, ge=1, le=100), session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin")
    return [{"action": x.action, "object_id": x.object_id, "at": x.at} for x in session.scalars(select(m.Audit).where(m.Audit.org_id == key.org_id).order_by(m.Audit.at.desc()).limit(limit)).all()]
@app.get("/v1/analytics")
def analytics(session: Session = Depends(db), key: m.AccessKey = Depends(principal)):
    require(key, "admin", "manager", "viewer")
    def count(table): return session.scalar(select(func.count()).select_from(table).where(table.org_id == key.org_id))
    return {"requests": count(m.AssistanceRequest), "resources": count(m.Resource), "announcements": count(m.Announcement), "envelopes_stored": count(m.Envelope), "receipts_stored_unverified": count(m.Receipt)}
@app.get("/health")
def health(): return {"status": "ok"}
