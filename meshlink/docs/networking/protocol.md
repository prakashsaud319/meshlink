# Direct protocol v1 (experimental)

Big-endian binary: magic `0x4d4c4e4b` (4 bytes), version (1), kind (1: HELLO=0, TEXT=1, RECEIPT=2), message UUID (16), sender routing UUID (16), recipient routing UUID (16), expiry epoch milliseconds (8), body byte length (4), strict UTF-8 body (0–8000). Total maximum parser input 8192 bytes, text limit 2000 Unicode code points. Control body must be empty. Reject unknown versions/types, trailing bytes, malformed UTF-8, bad sizes, expired frames and expiry more than 25 hours ahead.

HELLO uses zero recipient and exchanges local routing references after user-approved Nearby connection. No profile name in frame. No application public-key check yet. Each endpoint binds to one UUID for the session. TEXT and RECEIPT require the approved endpoint's bound sender and exact local recipient. A receipt must match the original text UUID, peer and expiry and is emitted after a durable Room insert. Identical retransmissions reissue the receipt; conflicting UUID/body/peer/expiry records are rejected. Empty text frames are rejected. Late receipts cannot revive expired/cancelled work. No read receipt or relay acceptance exists.

```mermaid
sequenceDiagram
  participant A as Sender
  participant B as Recipient
  A->>B: Nearby connection request
  Note over A,B: Both compare codes and explicitly approve
  A->>B: HELLO v1 / routing reference
  B->>A: HELLO v1 / routing reference
  A->>B: TEXT
  B->>B: Commit Room record
  B->>A: Destination receipt
  A->>A: Persist DESTINATION_DELIVERED
```

```mermaid
stateDiagram-v2
  [*] --> QUEUED: durable local insert
  QUEUED --> TRANSFERRING: approved matching peer
  TRANSFERRING --> RETRY_SCHEDULED: error or restart
  RETRY_SCHEDULED --> TRANSFERRING: bounded delay
  TRANSFERRING --> DESTINATION_DELIVERED: session-bound receipt
  QUEUED --> EXPIRED: lifetime exceeded
  TRANSFERRING --> EXPIRED: lifetime exceeded
  RETRY_SCHEDULED --> EXPIRED: lifetime exceeded
```

Defaults are engineering hypotheses: 24-hour lifetime, 2-second exponential retries capped at 5 minutes plus at most 1 second jitter, 5-second scheduler tick, no retry without an approved live peer. This initial parser is not the final encrypted-envelope protocol. Clock skew, flood resistance, signed receipts, replay defense across identity changes and canonical interoperable serialization remain open.

Kotlin foundation bounds each scheduler pass to 16 outbound messages and the SDK in-flight payload callback map to 128 entries. These are resource limits, not measured throughput guarantees. Diagnostics retain the last 30 coded events and never include private message bodies. Permission/radio errors stop sessions cleanly; no production path falls back to fake transport.
