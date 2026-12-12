# Initial threat model

Assets: message text, local history, profile, routing references, session authenticity. Adversaries: nearby impersonators, malformed senders, lost-device access, relay operators, cloud compromise, metadata observers. Trust boundaries: Android app sandbox, Nearby/Play services, transport peer, future server and relays.

Present controls: explicit code comparison, per-session protocol binding, bounded parser and Unicode limits, recipient checks, duplicate ID/body checks, expiration, capped records, app backup disabled, screenshots blocked, no message logging or location collection, no relay/cloud path.

Open critical risks: UUID identity spoofing across sessions, no cryptographically authenticated application receipts, plaintext app-private Room storage, peer flooding, clock manipulation, no forward secrecy at application layer, platform/Play services metadata, no independent security review. Displayed destination receipts describe a claim from the approved direct session, not a production-verified contact identity. A malicious approved peer can lie about its persistence.

This build is prominently experimental and supports fictional test messages only. Do not enable humanitarian operations with it. M3 requires established reviewed messaging libraries/protocol evaluation (offline prekeys, asynchronous delivery, replay handling, identity rotation, group membership), Android Keystore-backed key material, verified contact fingerprints, encrypted storage strategy and independent review. Do not invent cryptographic primitives.

Sensitive mode, relaying, groups, gateway and operational assistance are unavailable until these gates pass. No private keys are generated or stored by this initial milestone; local routing UUID is not secret key material.
