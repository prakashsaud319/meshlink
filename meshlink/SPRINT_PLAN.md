# Four-week implementation sprint

Planning window: **12 December 2026 – 8 January 2027**, Asia/Kathmandu. This is a prioritized development target, not a promise of production readiness. The master brief covers a much larger platform; security review, field validation and release gates cannot be replaced with a calendar deadline. Scope is reviewed at each weekly gate.

## Sprint 1 — 12–18 December: reproducible build and direct messaging

Goal: install the toolchain, produce a real native APK and validate two-phone offline communication.

- [ ] Install JDK 17, Android Studio, SDK 35/build tools, platform tools and Gradle dependencies.
- [ ] Run Android compilation, JVM tests and lint; resolve findings.
- [ ] Export and commit Room schema, run device database persistence test.
- [ ] Validate connection request rejection/approval and matching authentication codes on two phones.
- [ ] Exchange unique fictional messages offline in both directions; verify destination persistence receipts.
- [ ] Validate disconnected queuing, app restart, interrupted transfer, duplicate suppression and permission denial.
- [ ] Publish verified development evidence to private GitHub repository and maintain CI.

Exit gate: reproducible APK and recorded two-phone evidence. If phones are unavailable, retain the hardware blocker and continue independent implementation without claiming the gate passed.

## Sprint 2 — 19–25 December: durability and private communication

Goal: harden local messaging and establish a reviewed identity/encryption design before relaying.

- [ ] Expand Room contacts/conversations/receipts/transfers with migrations and indexes.
- [ ] Per-conversation drafts, retry/cancel/message details and retention/export/delete controls.
- [ ] Evaluate maintained offline-compatible messaging protocols/libraries; record decision and threat-model updates.
- [ ] Implement protected identity key references, contact verification and identity-change handling.
- [ ] Implement encrypted envelopes and authenticated receipts only under the reviewed design.
- [ ] Add replay/malformed-input tests and restore/recovery tests.

Exit gate: durable queue tests pass; private communication design reviewed and implementation verified. External review timing may extend beyond the four-week window.

## Sprint 3 — 26 December–1 January: bounded relaying and mobile usability

Goal: consent-based encrypted store-and-forward with truthful delivery status.

- [ ] Explicit relay consent, bounded storage, expiration and copy/hop budgets.
- [ ] Durable relay acceptance separate from destination receipt; duplicate-safe receipt return.
- [ ] Controlled three-phone and four-phone sequential tests, if hardware is available.
- [ ] Complete core onboarding, contacts, navigation, dark theme and accessible status labels.
- [ ] Nepali translation review and TalkBack/large-font checks.

Exit gate: encrypted relay evidence, consent tests and reviewed limitations. Do not ship relaying while Sprint 2 security gates remain open.

## Sprint 4 — 2–8 January: community workflow and controlled pilot candidate

Goal: integrate a narrow community workflow and prepare a reviewable pilot candidate.

- [ ] Selected-contact check-ins and assistance draft/confirmation/tracking; no false dispatch claims.
- [ ] Licensed offline-map proof of integration and explicit unavailable states.
- [ ] Optional FastAPI/PostGIS foundation and organisation permissions, only after local gates pass.
- [ ] Simulator comparisons, device reliability measurements and failure recovery exercises.
- [ ] Security/privacy/accessibility findings, pilot checklist, participant consent and release blockers.

Exit gate: documented controlled-test candidate with measured evidence. Full dashboard, complete group protocol, public deployment, recovery, security audit and production release remain backlog if unverified.

## Working rules

Use GitHub issues for sprint tasks and a `codex/` branch for each change. Open draft PRs with problem, implementation and actual validation. Keep `PROJECT_STATUS.md`, `ROADMAP.md` and `CHANGELOG.md` synchronized. Keep source and test fixtures in Git; exclude SDKs/installers, credentials, signing keys, caches and real user data. No background scheduled development has been configured; work progresses during active development sessions.
