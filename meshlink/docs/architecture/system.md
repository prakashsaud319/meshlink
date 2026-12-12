# Architecture and product specification — M0

Product scope: Android owners in Nepal exchange short messages without mandatory internet, phone number or cloud account. Direct local communication is the first validation gate. Preserve all later requirements in PRODUCT_BRIEF.md. Target Android 8–15 (API 26–35), subject to physical validation and compatible Play services.

```mermaid
flowchart LR
  UI[Native Android UI] --> Controller[Session controller]
  Controller --> DB[(Room local outbox/history)]
  Controller --> Protocol[Versioned bounded frame parser]
  Controller --> Transport[Transport interface]
  Transport --> Nearby[Nearby Connections P2P_CLUSTER]
  Nearby <--> Phone[Approved nearby phone]
```

Implementation boundaries: UI submits actions and observes controller events. Controller owns transport lifecycle; Room work runs on one serial executor, callbacks return to the main thread. Protocol is a separate JVM module. Database schema exports are versioned; never use destructive fallback. Receiving persistence precedes receipt. Sender never treats sendPayload success as destination persistence.

Sessions require visible app and explicit initiation, stop at onPause, end after 15 minutes, and have 30-second approval/15-second handshake deadlines. No foreground service or covert background work is implemented. Rotation intentionally stops the radio session. Drafts survive locally. Cloud, relay and location remain disabled.

## ADR 001: Nearby first

Use Google's supported cluster strategy instead of inventing Bluetooth interoperability. Requires compatible Google Play services; AOSP-only devices are unsupported. Transport encryption protects only the approved direct connection. Multi-hop and application identity require a separate reviewed design.

## ADR 002: small native Java foundation

Use Java 17, platform Android widgets, Room and a pure Java protocol module to minimize initial build surface. This deviates from the requested Kotlin Flow exposure; introduce Kotlin/Flow when expanding feature modules. Do not create empty Android feature modules. No dashboard UI before physical direct delivery.

## ADR 003: limited direct protocol

Use a bounded binary direct-session frame for M1 (not a stable public wire standard). CBOR/Protobuf and encrypted envelope design are deferred to M3 before interoperability or relaying. Unknown versions are rejected. Do not treat a UUID as authenticated long-term identity.

Acceptance: explicit approvals on both phones, genuine text receipt without internet, destination receipt only after durable insert, no invented peers, stopped session releases discovery and connections. M0 compatibility remains provisional until build succeeds; M1 requires hardware evidence.
