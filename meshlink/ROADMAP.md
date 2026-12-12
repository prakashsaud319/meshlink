# Persistent development tracker

Four-week target: [SPRINT_PLAN.md](SPRINT_PLAN.md). GitHub: https://github.com/prakashsaud319/meshlink. Sprint issues: #1–#4. Current draft implementation PR: #6 (stacked on #5). The private repository contains project source and reproducible artifacts; installer binaries and caches remain local.

- [x] Preserve full product requirements and initialize monorepo.
- [x] M0: product scope, architecture, threat model, privacy, permission matrix and pinned build configuration documented.
- [x] M0 cloud build gate: dependency resolution, Java compilation, APK assembly, 20 JVM protocol tests and Android lint passed. Local toolchain downloads remain active; physical verification is separate.
- [x] M1 source: native profile, permission flow, discovery, approval codes, direct bytes, persistent receiving, basic diagnostics.
- [x] Kotlin Android foundation source and StateFlow observation, preserving Room/wire compatibility (draft PR #6).
- [x] Kotlin foundation compilation/lint/unit/emulator gates at 0719fa8: APK built, 28 JVM and 12 emulator tests passed, lint 0 errors/15 warnings. See PROJECT_STATUS.md.
- [ ] M1 gate: successful APK build, install, direct two-phone offline exchange and receipts in both directions.
- [x] M2 partial: Room v1, durable outbox, drafts, startup recovery, exponential retry and deduplication source.
- [ ] M2 gate: device persistence/process-death tests, migration tests, per-conversation drafts, richer message lifecycle and retention controls.
- [ ] M3: reviewed identity and end-to-end encryption, Android Keystore, encrypted local storage, verified receipts, identity changes. A candidate design is documented in docs/architecture/offline-envelope-security.md; code and independent review are pending.
- [ ] M4: consent-based encrypted store-and-forward, budgets, relay persistence, receipt return.
- [ ] M5: complete mobile UX, onboarding, full Nepali review, dark theme and accessibility evaluation.
- [ ] M6: community features, groups, check-ins and assistance lifecycle.
- [ ] M7: MapLibre offline maps with licensed sources. MapLibre canvas exists; geographic package, download management, landmarks, resource layers and physical tests remain open.
- [ ] M8: optional FastAPI/PostGIS services and consent-based sync. API, migration and opaque storage prototype exist; Android opt-in client, cryptographic verification and production gates remain open.
- [ ] M9: authenticated organisation dashboard. Next.js dashboard prototype and role keys exist; deployment, access audit and real organisation validation remain open.
- [ ] M10: reproducible simulator and physical benchmarks.
  - Simulator source, ten scenarios and deterministic tests exist independently; physical research and radio validation remain open.
- [ ] M11: independent security/privacy review and controlled pilot procedures.
- [ ] M12: production signing, deployment and public-release gates.

Unchecked gates remain blockers even where source code exists. See PROJECT_STATUS.md for actual execution evidence.
