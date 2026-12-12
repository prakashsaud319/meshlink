# MeshLink project status

Session: 2026-12-12, Asia/Kathmandu. Current gate: **M0 build compatibility / M1 real two-phone verification pending**. Source is an experimental implementation, not a completed production communication platform.

## Implemented this session

- Preserved full master requirements; initialized structured monorepo, persistent roadmap and engineering rules.
- M0 product/architecture decisions, permission matrix, privacy/threat model, dependency report, database/protocol/design documentation and setup guides.
- Native Android Java source with local profile, version-aware permissions, real Nearby cluster discovery/advertising, temporary aliases, matching-code approval, protocol handshake and direct text payloads.
- Room v1 message history/outbox, local draft, startup recovery, duplicate checks, bounded retries, message expiration, persisted destination receipts. No transport-success-to-delivered shortcut.
- Five native destinations with truthful unavailable states for maps, assistance and check-ins. Partial Nepali resources and original vector logo.
- Independent research simulator: ten seeded scenarios, three routing policies, consent/storage/budget/expiry controls, delayed receipts and labeled report exports.
- CI source for Android checks, Node tests, dependency review and secret scanning. Remote CI not run.

## Verification evidence

- `npm test`: **25 passed, 0 failed** (simulator, repository invariants and text contrast). These do not verify Android runtime behavior.
- All 9 Java source files parsed with `java-parser`: syntax accepted. This is not Java compilation or SDK API compatibility validation.
- Android manifest and four resource XML files parsed successfully.
- Simulator CLI ran sequential-relay and 100-node scenarios and exported JSON/CSV/Markdown/SVG; all outputs carry simulation labels.
- Gradle wrapper JAR SHA-256 matches the upstream binary; Gradle distribution SHA-256 pinned.
- Android command attempted: `gradlew.bat :core:protocol:test :app:assembleDebug :app:lintDebug`. **Blocked before execution:** JAVA_HOME unset / java absent. No APK built.
- JDK/Android CLI downloads attempted from official distributors; requests stalled/timed out. Incomplete downloads remain under ignored workspace `.tools/`. Download processes were stopped; no global installation or configuration performed.
- Pure JVM JUnit tests: written (20 tests), **NOT RUN** without Java. Room instrumented test: written, **NOT RUN** without SDK/device. No claim of zero Android test failures; those checks have not executed.
- `git diff --check`: no whitespace errors in tracked diff; initial files are untracked and also inspected through repository tests/XML/source parsing.

## Requires physical verification

Two-phone offline exchange, actual discovery, matching-code flow, receiving persistence, receipt return, process restart, interrupted transfers, permission revocation, radio cleanup, device/Play services compatibility, TalkBack and large-font usability. Follow docs/testing/physical-devices.md. No device, range, battery, latency or physical multi-hop results are available.

## Known limitations and technical debt

No production identity keys/Keystore, end-to-end messaging encryption, encrypted Room storage, signed application receipts or identity-change verification. UUIDs are routing references only. Use fictional test messages. Approved malicious peers can misrepresent identity or persistence.

Java/controller callbacks currently replace requested Kotlin Flow; full Kotlin/Compose modularisation is deferred. Foreground-only sessions stop on app pause/rotation and expire at 15 minutes. Simultaneous connection collisions may need manual retry. Clock skew and flood resistance require further design. App-private unencrypted history is capped at 10,000 records; deletion/export/retention UX is unfinished. One global draft, latest 200 messages view, no full conversation/contact/group model yet. Room schema export and migrations require a successful build and later schema version. No maps, live assistance, relaying or backend is available. Nepali translation is partial and unreviewed. No accessibility or independent security audit completed.

## Next steps / exact resume commands

Install JDK 17 and Android SDK 35 as described in docs/setup/windows.md. From this workspace:

```powershell
cd meshlink
npm test
npm run simulate -- simulator/scenarios/direct.json
cd apps\android
java -version
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
adb devices -l
# After installing the APK on owner-controlled test phones:
.\gradlew.bat :app:connectedDebugAndroidTest
```

Resolve actual compiler/lint findings before marking compatibility complete. Install the same build on two phones; execute and record direct/offline/queue tests. Then expand M2 data model and review M3 security design before any relay or sensitive operational use. Preserve honest gate status in ROADMAP.md and CHANGELOG.md.

Created-file inventory: docs/testing/session-files.md. No pre-existing application files were modified; the workspace initially contained only `.git/`. No public deployment or external contact performed.
