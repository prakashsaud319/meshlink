# Changelog

## Kotlin Android foundation — 2026-12-12

Converted the Android Activity, Nearby transport, session controller and profile/permission coordinators to Kotlin with immutable StateFlow state. Kept the tested direct wire format and Room v1 schema compatible. Added explicit connection phases, code rejection/approval, disconnect actions, version-aware permission/radio failures and actual bounded diagnostics. Receipts now match message ID, approved peer and original expiry; transport completion never means recipient delivery. Added transfer limits, epoch-scoped callback/timer cleanup, Kotlin unit tests and isolated Android controller/storage tests. Added two-phone installation instructions and a data-preserving install script. Native build/emulator evidence is recorded in PROJECT_STATUS.md; physical communication remains unverified.

Local environment: Python 3.13.17/pip installed and checked. Android command-line tools 19.0 matched Google's repository checksum and were extracted. Other tool downloads remain resumable.

## Sprint 1 bootstrap — 2026-12-12

Created a private GitHub repository, four dated sprint issues and draft toolchain PR. Added a four-week plan, root test command, line-ending rules, resumable official tool downloads and download management script. Cloud CI compiled the native app, assembled an APK and passed 20 JVM protocol tests; initial lint failures exposed API-27 styling and incomplete Nepali resources. Added version-qualified styling, complete initial Nepali strings (review pending) and the actual generated Room v1 schema. Corrected CI SDK package setup and private-repository check permissions. Follow-up cloud build, lint, repository tests and secret scanning passed. Debug APK artifacts are available on GitHub. Physical radio communication remains unverified.

## 0.1.0 experimental — 2026-12-12

Initial native Android source and M0 architecture documentation. Added real Nearby transport abstraction, user approval/code comparison, bounded protocol, Room queue/history, destination persistence receipts, draft storage, retry/restart recovery and deterministic protocol test source. Partial English/Nepali resources. Added setup instructions, explicit privacy/security limitations and physical-device gates. Build and test execution evidence is maintained separately in PROJECT_STATUS.md.

## Verified Kotlin foundation build — 2026-12-12

CI run 48985217925 at 0719fa8 built the APK and passed 28 JVM tests, 12 API 30 emulator tests, repository checks and secret scanning. Lint: 0 errors, 15 warnings. APK hash and two-phone installation steps are in PROJECT_STATUS.md and docs/setup/two-phones.md. Physical radio communication remains unverified.
