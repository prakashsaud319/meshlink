# Kotlin Android foundation verification

Requested scope: the fifteen native Android communication items. The complete 3,361-line master brief and existing Markdown documentation were reviewed. The supplied navigation diagram is context for the long-term app, not evidence of functioning networking. No sample peers or successful deliveries are injected into the release/debug app.

| Requirement | Actual implementation | Evidence gate |
|---|---|---|
| Gradle dependencies | Kotlin Android 2.4.10, AGP 8.9.2, Gradle 8.11.1, JDK 17, SDK 35, Nearby/Room/coroutines | Kotlin compile, unit tests, assembly, lint |
| Manifest | Version-bounded location/Bluetooth declarations, Nearby Wi-Fi, no background/location collection service | Manifest processing and permission tests |
| Version-aware permissions | PermissionCoordinator, missing/denied/permanent denial paths, Play services/radio checks | SDK-level unit cases plus physical denial checks |
| Local profile | LocalProfileStore, Unicode validation, persisted random routing identity, no cloud registration | Unit/Android persistence tests |
| Nearby integration | NearbyTransport implements Transport with real ConnectionsClient | Compile; physical SDK behavior unverified |
| Advertising | Explicit user start, temporary alias, P2P_CLUSTER service ID | Physical test required |
| Discovery | Real EndpointDiscoveryCallback only | Physical test required |
| Incoming requests | ConnectionLifecycleCallback and pending approval StateFlow state | Deterministic controller tests; real requests need phones |
| Code comparison | SDK authentication digits on both phones, explicit match/reject dialog | Physical comparison required |
| Approval | No acceptConnection before user approval; success callback required | Deterministic controller tests plus physical gate |
| Text transfer | Bounded strict UTF-8 frame, real BYTES payload, queued if disconnected | Protocol/controller tests; physical transfer required |
| Receive display | Room commit then immutable message snapshot and native history | Controller/Room instrumentation; screen evaluation pending |
| Disconnect/recovery | Explicit disconnect, epoch-bound callbacks/timers, stop on app pause, bounded retries | Controller tests plus radio/process interruption tests |
| Diagnostics | Actual session/peer states, database pending count, completed transport count, rejected frames, last exchange, bounded event codes | Never interpreted as range/topology/human acknowledgement |
| Automated tests | JVM protocol, Kotlin permission/profile, Android Room/controller suites, Node checks | Record actual run results in PROJECT_STATUS.md |

The fake transport exists only inside `app/src/androidTest`; the production factory always creates NearbyTransport. Controller/storage tests use separately named SQLite databases and preferences; a read-only activity launch test uses normal application bootstrap without starting radios. Their results verify persistence/controller behavior, not real radio links.

Important boundaries: routing UUIDs are not cryptographically verified contact identities. Nearby direct transport security does not provide an application end-to-end relay protocol. Relaying, gateway, maps and operational assistance remain disabled. Debug builds are for fictional testing. No physical two-phone communication is marked verified without a recorded hardware result.

Install instructions: [../setup/two-phones.md](../setup/two-phones.md). Source changes and actual pass/fail results are recorded in PROJECT_STATUS.md and the draft Kotlin foundation PR.
