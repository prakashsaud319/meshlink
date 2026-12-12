import base64, os, uuid
from datetime import datetime, timedelta, timezone
os.environ["MESHLINK_DATABASE_URL"] = "sqlite:///./test-meshlink.db"
os.environ["MESHLINK_BOOTSTRAP_TOKEN"] = "fictional-test-bootstrap-token-only-123456"
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from app.db import Base, db
from app.main import app

engine = create_engine("sqlite://", connect_args={"check_same_thread": False}, poolclass=__import__("sqlalchemy").pool.StaticPool)
Session = sessionmaker(engine, expire_on_commit=False)
def override_db():
    with Session() as session: yield session
app.dependency_overrides[db] = override_db
client = TestClient(app)
def reset():
    Base.metadata.drop_all(engine); Base.metadata.create_all(engine)
def auth(token): return {"Authorization": f"Bearer {token}"}
def bootstrap():
    r = client.post("/v1/bootstrap", json={"name": "Fictional test organisation"}, headers={"X-Bootstrap-Token": os.environ["MESHLINK_BOOTSTRAP_TOKEN"]})
    assert r.status_code == 201, r.text
    return r.json()["admin_token"]
def device(admin, label, fingerprint):
    r = client.post("/v1/devices", headers=auth(admin), json={"label": label, "public_key_fingerprint": fingerprint})
    assert r.status_code == 201, r.text
    id = r.json()["id"]
    k = client.post("/v1/access-keys", headers=auth(admin), json={"label": label + " key", "role": "device", "device_id": id})
    assert k.status_code == 201, k.text
    return id, k.json()["token"]
def future(): return (datetime.now(timezone.utc) + timedelta(hours=1)).isoformat()

def test_bootstrap_permissions_and_real_empty_states():
    reset()
    assert client.get("/health").json() == {"status": "ok"}
    assert client.get("/v1/analytics").status_code == 401
    assert client.post("/v1/bootstrap", json={"name": "Test"}).status_code == 403
    admin = bootstrap()
    assert client.post("/v1/bootstrap", json={"name": "Another"}, headers={"X-Bootstrap-Token": os.environ["MESHLINK_BOOTSTRAP_TOKEN"]}).status_code == 409
    assert client.get("/v1/assistance", headers=auth(admin)).json() == []
    assert client.get("/v1/analytics", headers=auth(admin)).json()["requests"] == 0
    viewer = client.post("/v1/access-keys", headers=auth(admin), json={"label": "Observer", "role": "viewer"}).json()["token"]
    assert client.post("/v1/assistance", headers=auth(viewer), json={"category": "water", "summary": "Fictional only", "expires_at": future()}).status_code == 403
    assert client.get("/v1/audit", headers=auth(viewer)).status_code == 403

def test_assistance_resources_announcements_and_audit():
    reset(); admin = bootstrap()
    r = client.post("/v1/assistance", headers=auth(admin), json={"category": "water", "summary": "Fictional test request", "expires_at": future()})
    assert r.status_code == 201 and r.json()["state"] == "recorded"
    id = r.json()["id"]
    assert client.patch(f"/v1/assistance/{id}", headers=auth(admin), json={"state": "resolved"}).json()["state"] == "resolved"
    assert client.patch(f"/v1/assistance/{id}", headers=auth(admin), json={"state": "acknowledged"}).status_code == 409
    r = client.post("/v1/resources", headers=auth(admin), json={"title": "Fictional water point", "description": "Demo only"})
    assert r.status_code == 201 and r.json()["verified"] is False
    assert client.post(f"/v1/resources/{r.json()['id']}/verify", headers=auth(admin)).status_code == 409
    r = client.post("/v1/announcements", headers=auth(admin), json={"title": "Fictional exercise", "body": "This is a test"})
    assert r.status_code == 201 and r.json()["active"] is False
    assert client.post(f"/v1/announcements/{r.json()['id']}/publish", headers=auth(admin)).json()["active"] is True
    actions = [x["action"] for x in client.get("/v1/audit", headers=auth(admin)).json()]
    assert "assistance.resolved" in actions and "announcement.published_by_org" in actions
    assert all("Fictional" not in x for x in actions)
    assert client.get("/v1/analytics", headers=auth(admin)).json()["requests"] == 1

def test_ciphertext_stored_is_not_delivery_and_device_scopes():
    reset(); admin = bootstrap()
    sender, sender_key = device(admin, "Sender device", "a" * 64)
    recipient, recipient_key = device(admin, "Recipient device", "b" * 64)
    other, other_key = device(admin, "Other device", "c" * 64)
    envelope_id = str(uuid.uuid4())
    body = {"id": envelope_id, "sender_device_id": sender, "recipient_fingerprint": "b" * 64, "ciphertext_b64": base64.b64encode(bytes(range(64))).decode(), "expires_at": future()}
    assert client.post("/v1/sync/envelopes", headers=auth(other_key), json=body).status_code == 403
    result = client.post("/v1/sync/envelopes", headers=auth(sender_key), json=body)
    assert result.status_code == 201 and result.json()["status"] == "stored_on_server"
    assert client.post("/v1/sync/envelopes", headers=auth(sender_key), json=body).status_code == 409
    assert client.get("/v1/sync/envelopes", headers=auth(other_key), params={"device_id": other}).json() == []
    delivered = client.get("/v1/sync/envelopes", headers=auth(recipient_key), params={"device_id": recipient}).json()
    assert len(delivered) == 1 and delivered[0]["ciphertext_b64"] == body["ciphertext_b64"]
    assert client.get("/v1/sync/envelopes", headers=auth(other_key), params={"device_id": recipient}).status_code == 403
    receipt_id = str(uuid.uuid4())
    receipt = {"id": receipt_id, "envelope_id": envelope_id, "signed_payload_b64": base64.b64encode(bytes(range(64))).decode()}
    assert client.post("/v1/sync/receipts", headers=auth(other_key), json=receipt).status_code == 403
    r = client.post("/v1/sync/receipts", headers=auth(recipient_key), json=receipt)
    assert r.status_code == 201 and r.json()["status"] == "stored_unverified"
    assert client.get("/v1/sync/receipts", headers=auth(other_key), params={"envelope_id": envelope_id}).status_code == 403
    assert len(client.get("/v1/sync/receipts", headers=auth(sender_key), params={"envelope_id": envelope_id}).json()) == 1
    assert client.get("/v1/analytics", headers=auth(admin)).json()["receipts_stored_unverified"] == 1

def test_openapi_exposes_real_routes():
    spec = client.get("/openapi.json").json()
    assert "/v1/assistance" in spec["paths"] and "/v1/sync/envelopes" in spec["paths"]



def test_key_revocation_and_expiry_validation():
    reset(); admin = bootstrap()
    issued = client.post("/v1/access-keys", headers=auth(admin), json={"label": "Fictional viewer", "role": "viewer"}).json()
    assert client.get("/v1/resources", headers=auth(issued["token"])).status_code == 200
    assert client.delete(f"/v1/access-keys/{issued['id']}", headers=auth(admin)).status_code == 204
    assert client.get("/v1/resources", headers=auth(issued["token"])).status_code == 401
    assert client.post("/v1/assistance", headers=auth(admin), json={"category": "water", "summary": "Fictional expired request", "expires_at": (datetime.now(timezone.utc) - timedelta(minutes=1)).isoformat()}).status_code == 422
    assert client.post("/v1/assistance", headers=auth(admin), json={"category": "water", "summary": "Fictional naive timestamp", "expires_at": "2026-12-13T12:00:00"}).status_code == 422
