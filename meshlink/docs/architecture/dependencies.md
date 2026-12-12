# Dependency compatibility report

Inspected 2026-12-12. No dynamic dependency versions.

| Component | Pin | Rationale / validation |
|---|---|---|
| JDK | 17 | AGP 8.9 documented requirement |
| Gradle | 8.11.1 | AGP 8.9 compatibility; wrapper SHA-256 pinned |
| Android Gradle Plugin | 8.9.2 | Patch in the 8.9 family; compile/target 35 |
| Kotlin Android plugin | 2.4.10 | Kotlin's supported Gradle/AGP range includes Gradle 8.11.1 and AGP 8.9.2; actual build gate recorded in PROJECT_STATUS.md |
| Kotlin coroutines Android | 1.10.2 | StateFlow and main-thread UI collection; no cloud dependency |
| Android platform / build tools | 35 / 35.0.0 | AGP documented supported level |
| Nearby Connections | 19.5.1 | Verified in Google's Maven metadata and POM |
| Room | 2.6.1 | Java compilation/annotation processing verified in CI; generated v1 schema committed |
| JUnit | 4.13.2 | Deterministic JVM protocol tests |

Official sources:
- https://developer.android.com/build/releases/agp-8-9-0-release-notes
- https://developers.google.com/nearby/connections/android/get-started
- https://developers.google.com/nearby/connections/android/manage-connections
- https://developers.google.com/nearby/connections/android/exchange-data
- https://dl.google.com/dl/android/maven2/com/google/android/gms/play-services-nearby/maven-metadata.xml
- https://kotlinlang.org/docs/gradle-configure-project.html
- https://developer.android.com/build/kotlin-support
- https://github.com/ReactiveCircus/android-emulator-runner

Current permission documentation includes API 37 local network changes; this build targets API 35 and must be re-reviewed before raising target SDK. File payload permissions are omitted because only bounded BYTES payloads are supported. Foreground-service restrictions are avoided through foreground-only sessions; background communication requires a future lifecycle design and validation.

SDK, library resolution, runtime behavior, Kotlin migration and device compatibility must be measured, not inferred from this table. Nearby's exact radio selection is not exposed as a promise.

Cloud CI on 2026-12-12 resolved dependencies, compiled Java, passed 20 protocol tests and assembled a debug APK. AGP lint emitted Kotlin metadata diagnostics for Nearby 19.5.1 (metadata 2.4, reader expects 2.1); the Java compiler succeeded. Track this analysis limitation before moving to Kotlin or claiming complete dependency analysis. The initial lint gate also found API-qualified theme and missing Nepali translation errors; fixes are on the Sprint 1 branch. Physical transport remains unverified.
