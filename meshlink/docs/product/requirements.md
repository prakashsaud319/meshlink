# Product and software requirements baseline

Canonical full requirements: ../../PRODUCT_BRIEF.md. Current implementation scope: M0 foundation, M1 direct native Android exchange, partial M2 durability; research simulator is an independent local deliverable.

Functional acceptance: local profile without cloud account; version-aware explained runtime permissions; only real discovery results; temporary advertising alias; approve matching authentication digits on both phones; real BYTES text transfer; bounded UTF-8 parser; destination persistence before receipt; offline outbox and draft; manual retry after session interruption. No hidden radio sessions, no implicit relaying/gateway/location consent.

Nonfunctional acceptance remains to be measured: cold start, low-end phone responsiveness, process death recovery, bounded storage, accessibility/font scaling and power use. No invented delivery, range or battery results. All long-term modules remain in ROADMAP.md and the master brief. Future diagrams for relay, gateway and assistance must describe implemented event semantics before those modules are declared complete.

Release exclusions: security review incomplete, no signed end-to-end identity/receipts, app-level encryption absent, no field evidence. Build targets controlled fictional testing only.
