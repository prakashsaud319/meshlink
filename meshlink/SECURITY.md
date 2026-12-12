# Security

Experimental test build. End-to-end messaging identity, encrypted local database and cryptographically verified receipts are incomplete. Do not use sensitive content or rely on it for emergencies. Do not publish real messages, keys or locations in bug reports. Report issues privately to the project owner; a public reporting address has not been configured.

Production release requires independent security review and resolution of the risks in docs/security/threat-model.md.

The optional API/dashboard is a local development prototype. It stores bounded opaque ciphertext and signed-payload bytes but does **not** verify application signatures or destination delivery. Organisation summaries are ordinary database fields; use fictional records. Access keys are hashed in the database and the dashboard keeps the bearer token in an HttpOnly SameSite cookie for a local session. The Compose stack binds to loopback and has not been publicly deployed. Production use requires reviewed authentication, deployment hardening, encryption and privacy assessment.
