# Community assistance implementation boundaries and user flow

Status: architecture review; community assistance is **not implemented** in the current APK. The existing `Frame` supports HELLO, direct TEXT and a direct-session RECEIPT only. Room stores plaintext direct messages and the local routing UUID is not an authenticated long-term identity. The proposed offline envelope design is in `offline-envelope-security.md`; it is not yet implemented or independently reviewed. Private groups and sensitive requests remain disabled.

## Check-in flow

Home → I'm Safe → choose status → choose explicit recipients (individual contacts or an approved circle/group) → leave location off by default → preview exact status, recording time, freshness, recipients and expiry → confirm → persist one check-in record and one per-recipient delivery record → queue authenticated encrypted envelopes → update each recipient only on verified receipt. A transport callback does not count as delivery; missing replies do not imply a person is unsafe. History shows local recording, pending, delivered and expired counts with timestamps.

## Family circle and private group flow

Create a circle from verified contacts; each invitation and membership change requires an authenticated event and explicit acceptance. A group message produces separate encrypted envelopes for current eligible members; per-member state is shown as `delivered x of y` with the actual denominator. Removed members receive no newly created messages. The UI distinguishes stale membership after offline changes and never reports whole-group delivery from one receipt.

## Assistance request flow

Home → Request assistance → choose category (communication, water, food, shelter information, accessibility, transport information, other) → enter optional people count, short description, contact preference, accessibility needs and expiry → choose location scope (none by default, landmark, approximate area, precise only with separate explicit consent and permission) → choose named contacts/private group → review details, recipients, location scope, expiry and connectivity → confirm → persist and queue.

Tracking distinguishes locally saved, waiting, genuine relay acceptance, recipient-device delivery, recipient acknowledgement, organisation acceptance, explicit progress update, resolution, cancellation and expiration. A recipient acknowledgement requires a signed recipient action; an organisation state requires an authenticated configured organisation. Updates and cancellation are separate durable events; delayed recipients can receive them later, and cancellation cannot revoke already received copies. History retains the event source and timestamp. The confirmation screen states: **Delivery is not guaranteed. MeshLink does not dispatch real-world assistance or replace official emergency services.**

## Implementation gates

Before enabling these flows: define the reviewed envelope/identity/receipt design, Room schema and non-destructive migrations, location-sharing rules and retention, per-recipient event protocol, group membership conflict rules, storage quotas and authenticated UI state transitions. Use fictional fixtures confined to preview and tests. Then run unit, Room/controller, UI and physical multi-device tests. Simulated delivery never counts as physical delivery.
