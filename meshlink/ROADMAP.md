# Persistent development tracker

- [x] Preserve full product requirements and initialize monorepo.
- [x] M0: product scope, architecture, threat model, privacy, permission matrix and pinned build configuration documented.
- [ ] M0 gate: verify Android dependency resolution and build compatibility in an installed SDK.
- [x] M1 source: native profile, permission flow, discovery, approval codes, direct bytes, persistent receiving, basic diagnostics.
- [ ] M1 gate: successful APK build, install, direct two-phone offline exchange and receipts in both directions.
- [x] M2 partial: Room v1, durable outbox, drafts, startup recovery, exponential retry and deduplication source.
- [ ] M2 gate: device persistence/process-death tests, migration tests, per-conversation drafts, richer message lifecycle and retention controls.
- [ ] M3: reviewed identity and end-to-end encryption, Android Keystore, encrypted local storage, verified receipts, identity changes.
- [ ] M4: consent-based encrypted store-and-forward, budgets, relay persistence, receipt return.
- [ ] M5: complete mobile UX, onboarding, full Nepali review, dark theme and accessibility evaluation.
- [ ] M6: community features, groups, check-ins and assistance lifecycle.
- [ ] M7: MapLibre offline maps with licensed sources.
- [ ] M8: optional FastAPI/PostGIS services and consent-based sync.
- [ ] M9: authenticated organisation dashboard.
- [ ] M10: reproducible simulator and physical benchmarks.
  - Simulator source, ten scenarios and deterministic tests exist independently; physical research and radio validation remain open.
- [ ] M11: independent security/privacy review and controlled pilot procedures.
- [ ] M12: production signing, deployment and public-release gates.

Unchecked gates remain blockers even where source code exists. See PROJECT_STATUS.md for actual execution evidence.
