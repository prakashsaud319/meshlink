# MeshLink project status

Session date: 2026-12-12 (Asia/Kathmandu). Current work: **optional FastAPI/PostGIS service and organisation dashboard**; Android M1 remains a separate hardware gate. Physical two-phone communication remains **UNVERIFIED**.

Repository: https://github.com/prakashsaud319/meshlink (private). Current branch: `codex/optional-backend-dashboard`. Draft PR: https://github.com/prakashsaud319/meshlink/pull/7, stacked on the Android foundation PR #6. The complete master brief and existing project documentation were reviewed; the supplied navigation diagram is retained as a product reference. This branch adds the owner-requested optional services while keeping the offline Android path independent.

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
- First Kotlin compile exposed an Int/Float layout-weight mismatch, corrected to `1f`. Run [48984008265](https://github.com/prakashsaud319/meshlink/actions/runs/48984008265) at `e096216` passed Kotlin compilation, APK assembly, all **28 JVM tests** (20 protocol + 8 Kotlin), lint (**0 errors, 17 warnings**) and **12 Android API 30 emulator tests**. Backup exclusions and offline language packaging were tightened afterward. Final run [48985217925](https://github.com/prakashsaud319/meshlink/actions/runs/48985217925) at `0719fa8` passed compilation, assembly and all 28 JVM tests; lint reports **0 errors and 15 warnings**. All **12 Android API 30 emulator tests passed, 0 failures/errors/skips**, including the real activity launch, isolated Room persistence and controller/approval/receipt cases. Repository checks and secret scanning also passed. The final evidence update changes documentation only.
- No physical devices returned by ADB. No real discovery, phone-to-phone text, destination receipt return, radio range, latency or battery result has been verified.
- GitHub dependency review is unavailable for the private repository and is explicitly skipped; do not count that as a vulnerability review.

## Built application

Final application APK: workspace `.tools/ci/final/meshlink-debug-apk/app-debug.apk`, **3,115,975 bytes**. SHA-256: `2a52ce96f6fd1b44e0fc4b2270dd0f6aae3d9093a2fdc0e3509a7f0087def520`.

[GitHub APK artifact](https://github.com/prakashsaud319/meshlink/actions/runs/48985217925/artifacts/16621970223). APK DEX inspection confirms the production NearbyTransport exists and the androidTest fake transport is absent. APK bytes/caches are local/Actions artifacts, not committed as source.

## Local development tools

Python 3.13.17 and pip 26.2.2 were installed per-user from the signature-verified Python Software Foundation installer and verified. Executable: `%LOCALAPPDATA%\Programs\Python\Python313\python.exe`.

Android command-line tools 19.0 downloaded, matched Google's official repository SHA1 `54a582f3bf73e04253602f2d1c80bd5868aac115` and were extracted to workspace `.tools/android-sdk/cmdline-tools/latest`. JDK 17, Android Studio and Docker Desktop downloads remain active/resumable through Windows BITS. Platform Tools 37.0.4 downloaded, matched the official checksum and were extracted to `.tools/android-sdk/platform-tools`; ADB 1.0.41 runs and finds no attached phones. SDK Platform 35/build tools downloads are queued; SDK installation needs a usable JDK. No local Android build is claimed yet.

## Known limitations / technical debt

Routing UUIDs are not cryptographically verified contact identities. No reviewed application end-to-end envelope, signed receipt protocol, encrypted Room storage, relay, gateway, maps or operational assistance exists. Use fictional test messages. An approved malicious peer can still misrepresent identity/persistence. ADR 005 selects a Tink HPKE/signature/Keystore prototype design for future implementation; independent security/privacy review is still pending. No encrypted envelope code is present.

Room schema and standalone protocol remain Java to preserve data/wire compatibility. One global draft and a latest-200 history view remain; full conversation/contact models and migration/retention controls are later work. Nepali translation needs native-speaker review. Foreground sessions stop on pause/rotation. Simultaneous request collisions, clock skew, background behavior and accessibility require device evaluation. Remaining lint warnings include intentionally durable preference commits, API-gated permission constants/attributes, SDK 35 being older than the latest target, available dependency upgrades and one unused tagline. They are not compilation errors; Nearby/Kotlin metadata-analysis limitations of the older AGP lint engine remain tracked in the dependency report.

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

## Liquid glass UI pass — 2026-12-12

Commit `245a996` applies translucent rounded panels, cool borders, restrained elevation and a soft background gradient to the current native Home, Nearby, chat and bottom navigation. GitHub run [48987593035](https://github.com/prakashsaud319/meshlink/actions/runs/48987593035) passed repository checks, secret scanning, Android build/lint/unit checks and the Android emulator suite. This is a visual pass on the existing View UI, not a Compose migration or completion of the full M5 design system. Physical small/large/landscape, dark mode and 200% text/TalkBack review remain open.

## Offline geography — 2026-12-12

MapLibre Android 13.5.5 OpenGL dependency and a local empty development canvas were added on branch `codex/kotlin-android-foundation`. No map tile package, offline region download UI, saved landmark, current resource layer or location sharing is implemented. A resumable Geofabrik Nepal raw-source download is queued locally; it is not bundled or rendered. Map data licensing and remaining work are recorded in docs/architecture/offline-map-data.md. CI run [48989865424](https://github.com/prakashsaud319/meshlink/actions/runs/48989865424) passed repository checks, Android build/lint/unit checks, secret scanning and the Android emulator suite for the MapLibre canvas. No map-package rendering or offline-download test was possible because no package is installed. Do not mark M7 complete.

## Optional backend and dashboard — 2026-12-12

- FastAPI prototype with one-time local bootstrap, organisation-scoped role keys, device registration, bounded opaque envelope and receipt storage, assistance/resource/announcement records, audit history and aggregate-only analytics. Server receipt storage is explicitly **unverified** and never changes Android delivery state. Android has no online client or mandatory authentication.
- PostgreSQL 17/PostGIS 3.5 initial Alembic migration with a generated geography resource column and spatial index. A loopback-only Docker Compose setup defines database, API and Next.js dashboard. The dashboard proxies actual API responses and presents loading, empty, offline, error and permission-denied states.
- Local Python tests: **5 passed** on isolated SQLite; fresh SQLite migration and `alembic check` passed. Dashboard status tests: **2 passed**. Root repository tests: **25 passed**. Generated OpenAPI snapshot contains **15 paths**.
- [Optional-services CI run 48993457302](https://github.com/prakashsaud319/meshlink/actions/runs/48993457302) passed API tests, PostgreSQL/PostGIS migration and schema check, dashboard unit tests and Next.js production build. [Optional-services CI run 48993683187](https://github.com/prakashsaud319/meshlink/actions/runs/48993683187) also passed the full loopback Docker Compose smoke test: PostGIS, FastAPI `/health` and the dashboard responded. Local `npm ci` hit a registry idle timeout; Docker Desktop is not installed here, so no Windows-local container startup is claimed.
- No production authentication, Android envelope generation/verification, device-side online sync, public deployment or real organisation data exists. Private data should not be entered in this prototype. Use fictional records only.
