"""Initial optional service schema and PostGIS resource location index."""
from alembic import op
import sqlalchemy as sa

revision = "0001_initial"
down_revision = None
branch_labels = None
depends_on = None

def upgrade():
    if op.get_bind().dialect.name == "postgresql": op.execute("CREATE EXTENSION IF NOT EXISTS postgis")
    op.create_table("organisations",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("name", sa.String(120), nullable=False, unique=True),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False))
    op.create_table("devices",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("label", sa.String(80), nullable=False), sa.Column("public_key_fingerprint", sa.String(128), nullable=False),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False), sa.UniqueConstraint("org_id", "public_key_fingerprint"))
    op.create_index("ix_devices_org_id", "devices", ["org_id"])
    op.create_table("access_keys",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("label", sa.String(80), nullable=False), sa.Column("role", sa.String(24), nullable=False),
        sa.Column("device_id", sa.String(36), sa.ForeignKey("devices.id")), sa.Column("token_hash", sa.String(64), unique=True, nullable=False),
        sa.Column("revoked", sa.Boolean(), nullable=False), sa.Column("created_at", sa.DateTime(timezone=True), nullable=False))
    op.create_index("ix_access_keys_org_id", "access_keys", ["org_id"])
    op.create_table("envelopes",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("sender_device_id", sa.String(36), sa.ForeignKey("devices.id"), nullable=False),
        sa.Column("recipient_fingerprint", sa.String(128), nullable=False), sa.Column("ciphertext", sa.LargeBinary(), nullable=False),
        sa.Column("expires_at", sa.DateTime(timezone=True), nullable=False), sa.Column("stored_at", sa.DateTime(timezone=True), nullable=False))
    for name in ("org_id", "recipient_fingerprint", "expires_at"): op.create_index("ix_envelopes_" + name, "envelopes", [name])
    op.create_table("receipts",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("envelope_id", sa.String(36), sa.ForeignKey("envelopes.id"), nullable=False),
        sa.Column("signed_payload", sa.LargeBinary(), nullable=False), sa.Column("stored_at", sa.DateTime(timezone=True), nullable=False))
    for name in ("org_id", "envelope_id"): op.create_index("ix_receipts_" + name, "receipts", [name])
    op.create_table("assistance_requests",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("category", sa.String(40), nullable=False), sa.Column("summary", sa.String(240), nullable=False),
        sa.Column("state", sa.String(24), nullable=False), sa.Column("source", sa.String(24), nullable=False),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False), sa.Column("expires_at", sa.DateTime(timezone=True), nullable=False),
        sa.CheckConstraint("state IN ('recorded','acknowledged','in_progress','resolved','cancelled')"))
    op.create_index("ix_assistance_requests_org_id", "assistance_requests", ["org_id"])
    op.create_table("resources",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("title", sa.String(120), nullable=False), sa.Column("description", sa.Text(), nullable=False),
        sa.Column("latitude", sa.Double()), sa.Column("longitude", sa.Double()), sa.Column("verified", sa.Boolean(), nullable=False),
        sa.Column("observed_at", sa.DateTime(timezone=True)), sa.Column("created_at", sa.DateTime(timezone=True), nullable=False))
    op.create_index("ix_resources_org_id", "resources", ["org_id"])
    op.create_table("announcements",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("title", sa.String(120), nullable=False), sa.Column("body", sa.Text(), nullable=False),
        sa.Column("active", sa.Boolean(), nullable=False), sa.Column("created_at", sa.DateTime(timezone=True), nullable=False))
    op.create_index("ix_announcements_org_id", "announcements", ["org_id"])
    op.create_table("audit_events",
        sa.Column("id", sa.String(36), primary_key=True), sa.Column("org_id", sa.String(36), sa.ForeignKey("organisations.id"), nullable=False),
        sa.Column("actor_key_id", sa.String(36), nullable=False), sa.Column("action", sa.String(80), nullable=False),
        sa.Column("object_id", sa.String(36), nullable=False), sa.Column("at", sa.DateTime(timezone=True), nullable=False))
    op.create_index("ix_audit_events_org_id", "audit_events", ["org_id"])
    if op.get_bind().dialect.name == "postgresql":
        op.execute("ALTER TABLE resources ADD COLUMN location geography(Point,4326) GENERATED ALWAYS AS (CASE WHEN latitude IS NOT NULL AND longitude IS NOT NULL THEN ST_SetSRID(ST_MakePoint(longitude, latitude),4326)::geography ELSE NULL END) STORED")
        op.execute("CREATE INDEX ix_resources_location ON resources USING GIST (location)")

def downgrade():
    for table in ("audit_events", "announcements", "resources", "assistance_requests", "receipts", "envelopes", "access_keys", "devices", "organisations"):
        op.drop_table(table)
