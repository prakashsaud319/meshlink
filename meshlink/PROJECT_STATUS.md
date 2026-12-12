# MeshLink project status

Session date: 2026-12-12 (Asia/Kathmandu). Current milestone: **M1 — Kotlin native Android communication foundation**. Physical two-phone communication remains **UNVERIFIED**.

Repository: https://github.com/prakashsaud319/meshlink (private). Current branch: `codex/kotlin-android-foundation`. Draft PR: https://github.com/prakashsaud319/meshlink/pull/6, stacked on sprint bootstrap PR #5. The complete master brief and existing project documentation were reviewed; the supplied navigation diagram is retained as a product reference. The active scope is the fifteen Android foundation requirements, not unrelated web/dashboard work.

## Implemented source

- Kotlin Android Studio app with JDK/JVM target 17, pinned Kotlin Android plugin, Nearby/Room/coroutines dependencies and Android manifest.
- Version-aware permission coordinator: granted/not requested/denied/permanent denial, Play services/hardware/radio checks, explicit settings actions; no coordinates collected.
- Offline local profile, Unicode validation, durable routing UUID and draft; no cloud login, phone number or email required.
- Actual Nearby P2P_CLUSTER advertising/discovery, temporary session aliases, incoming requests, SDK authentication digits, explicit approval/rejection and real BYTES payloads.
- Kotlin transport abstraction and immutable StateFlow snapshots; the production factory always creates NearbyTransport.
- Real connection phases, explicit disconnect, stale callback/timer protection, 15-minute foreground-only sessions and permission-failure cleanup.
- Room-backed text history/outbox, bounded retries, strict frame validation, duplicate suppression, original-expiry receipt checks and receiver persistence before destination receipt.
- Clean native profile/Home/Nearby/Chats/More diagnostics, English/Nepali resources, actual pending/transfer/rejection/last-exchange values and bounded coded event history. No message body is logged in diagnostics.
- Pure JVM protocol tests, Kotlin permission/profile tests, Android controller/database tests and a read-only native launch test. Fake transport is confined to androidTest; no fake users or successes are injected into the app.
- Exact two-phone build/install/test guide and an installation script that does not erase app data.

## Real verification results

- Local `npm test`: **25 passed, 0 failed** after Kotlin/source-resource updates.
- Android resource XML parsed successfully; installation/download PowerShell scripts passed syntax parsing.
- Earlier Java baseline: cloud Java compilation, APK assembly, lint and 20 JVM protocol tests passed. This is historical baseline evidence, not proof of the new Kotlin APK.
- First Kotlin compile exposed an Int/Float layout-weight mismatch, corrected to `1f`. Run [48984008265](https://github.com/prakashsaud319/meshlink/actions/runs/48984008265) at `e096216` passed Kotlin compilation, APK assembly, all **28 JVM tests** (20 protocol + 8 Kotlin), lint (**0 errors, 17 warnings**) and **12 Android API 30 emulator tests**. Backup exclusions and offline language packaging were tightened afterward; final rebuild is pending.
- No physical devices returned by ADB. No real discovery, phone-to-phone text, destination receipt return, radio range, latency or battery result has been verified.
- GitHub dependency review is unavailable for the private repository and is explicitly skipped; do not count that as a vulnerability review.

## Local development tools

Python 3.13.17 and pip 26.2.2 were installed per-user from the signature-verified Python Software Foundation installer and verified. Executable: `%LOCALAPPDATA%\Programs\Python\Python313\python.exe`.

Android command-line tools 19.0 downloaded, matched Google's official repository SHA1 `54a582f3bf73e04253602f2d1c80bd5868aac115` and were extracted to workspace `.tools/android-sdk/cmdline-tools/latest`. JDK 17, Android Studio and Docker Desktop downloads remain active/resumable through Windows BITS. Platform Tools 37.0.4 downloaded, matched the official checksum and were extracted to `.tools/android-sdk/platform-tools`; ADB 1.0.41 runs and finds no attached phones. SDK Platform 35/build tools downloads are queued; SDK installation needs a usable JDK. No local Android build is claimed yet.

## Known limitations / technical debt

Routing UUIDs are not cryptographically verified contact identities. No reviewed application end-to-end envelope, signed receipt protocol, encrypted Room storage, relay, gateway, maps or operational assistance exists. Use fictional test messages. An approved malicious peer can still misrepresent identity/persistence. Independent security/privacy review is pending.

Room schema and standalone protocol remain Java to preserve data/wire compatibility. One global draft and a latest-200 history view remain; full conversation/contact models and migration/retention controls are later work. Nepali translation needs native-speaker review. Foreground sessions stop on pause/rotation. Simultaneous request collisions, clock skew, background behavior and accessibility require device evaluation. Nearby/Kotlin metadata diagnostics from the older AGP lint engine remain tracked in the dependency report until the new run is inspected.

## Resume / verification

From the Git repository root:

```powershell
git status
git pull --ff-only
npm test
.\meshlink\scripts\dev-downloads.ps1 -Finalize
gh pr checks 6 --repo prakashsaud319/meshlink
```

After configuring JDK 17 and SDK 35:

```powershell
cd meshlink\apps\android
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

From repository root, after connecting two owner-controlled phones and approving USB debugging:

```powershell
adb devices -l
.\meshlink\scripts\install-on-two-phones.ps1 -PhoneA SERIAL_A -PhoneB SERIAL_B
```

See `docs/setup/two-phones.md` for matching-code approval, an actual offline exchange in both directions, queue/restart checks and signing-key troubleshooting. Installation/build/emulator success is not physical communication evidence. No public deployment or external organisation contact occurred.
