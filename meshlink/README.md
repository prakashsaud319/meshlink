# MeshLink

**Communication Beyond Connectivity** — native Android, offline first, initial focus Nepal.

Experimental engineering build. Test messages only. No claim of emergency-service integration, production security, verified radio range, multi-hop delivery or release readiness.

Start with [PROJECT_STATUS.md](PROJECT_STATUS.md), [Windows setup](docs/setup/windows.md), and [physical verification](docs/testing/physical-devices.md). The complete supplied requirements are preserved in [PRODUCT_BRIEF.md](PRODUCT_BRIEF.md).

Implemented source: native Android UI, local profile, explicit runtime permissions, real Nearby Connections cluster transport, authentication-code approval, protocol negotiation, Room-backed direct message queue, bounded retry, receiver persistence before receipt, duplicate suppression, English and partial Nepali resources. No sample peers are injected.

The current implementation uses Java 17 and observable controller callbacks; Kotlin Flow/Compose adoption remains an architectural follow-up. A persistent UUID is a routing reference, **not a cryptographic identity**. The build deliberately has no relay, gateway, cloud upload or sensitive operational mode.

```powershell
cd apps\android
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
# Requires two compatible owner-controlled Android devices with Google Play services:
.\gradlew.bat :app:connectedDebugAndroidTest
```

APK after a successful build: `apps/android/app/build/outputs/apk/debug/app-debug.apk`.

Architecture and readiness are tracked in `docs/architecture/`, `docs/security/`, and ROADMAP.md. Placeholder service directories describe deferred scope; they are not functioning services.

The independent research simulator requires Node 22+ and has no npm dependencies:

```powershell
# From meshlink:
npm test
npm run simulate -- simulator/scenarios/direct.json
```

All simulation artifacts are labeled and are not evidence of Android communication. Repository CI lives at `../.github/workflows/ci.yml` because the Git root is the parent of `meshlink/`.
