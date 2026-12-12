# ADR 005 — Offline envelope security design candidate

Status: **selected engineering design for prototype implementation; not independently reviewed or production approved**. Decision date: 2026-12-12. The previous direct `Frame` remains an experimental protocol and cannot be used to relay private text. This ADR supplies the missing design direction for M3/M4 and community assistance; it does not claim that code or physical tests exist.

## Library and protocol selection

Use Google Tink's maintained Java/Android primitives for application encryption and signatures. Encrypt a separate immutable payload to each verified recipient with Tink HPKE hybrid encryption. Sign canonical envelope fields and ciphertext with a long-term sender signing key; sign each destination receipt with the destination's key. Use Android Keystore to wrap stored private keysets and local data keys. Use AEAD with random nonces and associated data for app-private message/relay records at rest. The Android minimum API 26 and exact Tink artifact/version need a reproducible build and device compatibility check before implementation.

This is **not** the Signal Protocol or MLS. Tink provides cryptographic building blocks, not an entire messaging protocol or forward secrecy. HPKE public keys allow encryption while the recipient is offline, but key rotation, replay windows, identity changes and group membership are MeshLink protocol obligations. For small private groups, create one envelope per verified member. Do not claim group delivery until each intended member's authenticated receipt arrives. Do not put precise location, names or plaintext in the routing header.

Signal's libsignal repository says use outside Signal is unsupported and APIs may change; adopting it here would introduce an unsupported integration. MLS assumes a delivery service and ordered group state; offline opportunistic contacts need a separate ordering/conflict solution. These are reasons to defer both for this prototype, not claims that they are insecure.

## Identity and contact verification

A locally generated signing key and HPKE recipient key are distinct from the existing routing UUID. Never infer long-term identity from Nearby authentication digits or a UUID. Exchange a versioned contact bundle during an explicitly approved direct session. Display the signing-key fingerprint for in-person comparison; a contact stays **unverified** until the user confirms it. Block sensitive/group/assistance transmissions to unverified contacts. Store key changes as pending warnings; never silently replace an accepted key. Establish a recovery and re-enrolment flow before real-world use. Private keys and unwrapped data keys never enter logs, screenshots, Git or diagnostic exports.

## Canonical envelope

Use a bounded, versioned deterministic serialization (e.g. protobuf deterministic bytes with a pinned schema and cross-language test vectors). The immutable signed portion includes domain separator, protocol version, message UUID, sender fingerprint, recipient fingerprint, creation time, expiry, content type, ciphertext digest, recipient key ID and ciphertext. HPKE encryption context binds the same identifiers/version/expiry/content type. Reject unknown versions, invalid signatures, unknown or changed keys, excessive size/nesting, expiry, self-sends and conflicting duplicate UUIDs before durable insertion.

Forwarding fields are **mutable and untrusted**: remaining hops/copies, previous peer, received time and attempt ID. A relay can reduce budgets but cannot change the immutable signed content. Each relay enforces its own quota and consent, persists before relay acceptance, and never decrypts recipient ciphertext. A destination decrypts, validates sender identity, commits locally, then signs a receipt binding the message ID, sender and destination fingerprints, original expiry and ciphertext digest. Relays forward this opaque signed receipt; only the originator changes to destination-delivered after verification. Relay acceptance, Nearby payload success and a recipient's manual acknowledgement are distinct events.

## Store and forward policy

Default relay consent **off**. Cap original message lifetime at 24 hours, hop budget at 4 and initial copy budget at 4; make these versioned policy limits, not guarantees. Cap envelope size, relay record count and total encrypted bytes. Store per-peer attempt records with persistent retry time, transfer outcome and last budget state. Recover in-flight attempts after process restart as retryable, never as delivered. Decrement copy budget only for a persisted acceptance event; never create extra copies when peer outcome is unknown. Expired copies/receipts are deleted according to documented retention. Disable relay starts under low-battery conditions unless explicitly overridden by the owner; do not auto-enable radios/background service.

## Open gates before enabling sensitive use

1. Produce canonical schema and known-answer vectors for HPKE, signature, AEAD, tamper and key-change cases. Pin and verify Tink dependency, Android API support and Keystore behavior on test devices.
2. Implement a non-destructive Room migration for identities, encrypted envelopes, relay/receipt records, consent and per-peer transfer attempts. Verify old direct history remains accessible and backup exclusions still cover keys/database.
3. Build deterministic A→B→C and A→B→C→D tests with separate persistent stores, restarts, no direct A↔C/A↔D links, budget exhaustion, duplicate/expiry/quota/denial and delayed receipt return.
4. Execute the physical procedure in `docs/testing/sequential-relay-physical.md`. Automated transport simulation does not prove actual Nearby delivery.
5. Obtain independent cryptographic/protocol/privacy review before production or sensitive assistance use. Tink's reviewed primitives do not imply MeshLink's composed protocol is reviewed.

## Primary references

- [Tink hybrid encryption](https://developers.google.com/tink/hybrid) and [Tink Java setup](https://developers.google.com/tink/setup/java).
- [Tink digital signatures](https://developers.google.com/tink/digital-signature) and [supported key types](https://developers.google.com/tink/supported-key-types).
- [Android Keystore key specification](https://developer.android.com/reference/android/security/keystore/KeyGenParameterSpec).
- [Signal libsignal support statement](https://github.com/signalapp/libsignal).
- [IETF MLS RFC 9420](https://www.rfc-editor.org/rfc/rfc9420).
