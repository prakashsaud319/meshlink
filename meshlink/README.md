# MeshLink

**Communication Beyond Connectivity** — native Android, offline first, initial focus Nepal.

Experimental engineering build. Test messages only. No claim of emergency-service integration, production security, verified radio range, multi-hop delivery or release readiness.

Start with [PROJECT_STATUS.md](PROJECT_STATUS.md), [Windows setup](docs/setup/windows.md), and [physical verification](docs/testing/physical-devices.md). The complete supplied requirements are preserved in [PRODUCT_BRIEF.md](PRODUCT_BRIEF.md).

Implemented source: Kotlin native Android UI, local profile, version-aware runtime permissions, real Nearby Connections cluster transport, authentication-code approval, protocol negotiation, Room-backed direct message queue, bounded retry, receiver persistence before receipt, duplicate suppression and initial English/Nepali resources. No sample peers are injected.

The Android app uses Kotlin and StateFlow with JVM target 17. The compatible Room schema/DAO and standalone wire protocol remain Java. A persistent UUID is a routing reference, **not a cryptographic identity**. The Android build deliberately has no relay, gateway, cloud upload or sensitive operational mode. A separate optional local API/dashboard prototype is available and does not change Android offline operation.

Follow [the two-phone installation guide](docs/setup/two-phones.md) for exact APK build/install commands and an honest offline verification procedure. [Foundation coverage](docs/testing/android-foundation.md) maps the fifteen requested requirements to implementation and evidence gates.

```powershell
cd apps\android
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
# Requires two compatible owner-controlled Android devices with Google Play services:
.\gradlew.bat :app:connectedDebugAndroidTest
```

APK after a successful build: `apps/android/app/build/outputs/apk/debug/app-debug.apk`.

Architecture and readiness are tracked in `docs/architecture/`, `docs/security/`, and ROADMAP.md. The optional [API](services/api/README.md), [dashboard](apps/dashboard/README.md), and [Docker setup](infrastructure/docker/README.md) are prototypes; production security and Android sync are separate gates.

The independent research simulator requires Node 22+ and has no npm dependencies:

```powershell
# From meshlink:
npm test
npm run simulate -- simulator/scenarios/direct.json
```

All simulation artifacts are labeled and are not evidence of Android communication. Repository CI lives at `../.github/workflows/ci.yml` because the Git root is the parent of `meshlink/`.
