# Physical-device verification — NOT YET RUN

Use fictional test messages, two owner-controlled compatible Android phones and the same APK. Record device models, Android/Play services versions, APK hash, environment and test times. Do not contact an emergency organisation.

## Direct exchange gate

1. Build and install the debug APK on phones A and B. Run instrumented database test on a connected device.
2. Disable mobile data and disconnect from internet; leave Bluetooth/Wi-Fi available. Record that external internet is unavailable.
3. Create independent local profiles, grant explained permissions, start Nearby on both phones and keep apps visible.
4. Discover the other phone, request a connection, compare actual codes in person. Test rejection first: no data must flow after rejection.
5. Request again, approve matching codes on both devices. Require protocol session count to increase before sending.
6. Open Chats and send a unique fictional text including Nepali and emoji. Confirm the exact text appears on B.
7. Confirm A changes to destination saved only after B persists it. This is not a human read acknowledgement.
8. Repeat B to A. Record actual observations; a build or send callback alone is not a pass.

## Durable queue gate

1. Retain the peer routing reference, stop sessions, queue a unique message. Confirm history shows saved/waiting.
2. Close and reopen the app. Confirm queued content persists.
3. Reconnect and compare codes again. Confirm delivery and receipt.
4. Interrupt a transfer, reconnect, verify bounded retries and no duplicate display. Verify duplicate receipt does not downgrade state.
5. Background either phone and rotate a phone: session must stop safely. Restart manually.

## Failure/accessibility gate

Revoke permissions, disable radios, reject codes, use outdated/missing Play services, deny requests, test maximum Unicode, test low storage, process termination, clock skew, 200% font size, TalkBack, landscape and navigation with a draft. Record failures. No permission denial may create fake peers. Native Nepali review is pending.

## Deferred gates

Three/four-phone encrypted relay, permanent identity verification, signed receipts, group delivery, maps, battery measurement and gateway tests cannot pass with this build. They require later implementations. Simulator results must never be recorded as field evidence.

| Test | Result | Evidence |
|---|---|---|
| Two-phone offline exchange | NOT RUN | Hardware unavailable |
| Destination receipt return | NOT RUN | Hardware unavailable |
| Room reopen/dedup instrumented test | PASSED ON EMULATOR | API 30 CI run 48984008265; physical-device run still pending |
| Physical relay | NOT IMPLEMENTED | M4 |
| Battery/range/latency benchmark | NOT RUN | No measurements |
