# Sequential relay physical test — pending implementation

Status: **NOT RUN / NOT IMPLEMENTED**. This is a procedure for the future encrypted relay build. The current APK supports approved direct sessions only. Record actual observations in a separate dated result file; do not infer radio success from deterministic simulation.

## Equipment and controls

Use three or four owner-controlled Android 8+ phones with compatible Google Play services and the same signed APK. Record device model, Android and Play services versions, APK SHA-256, battery percentage, wall-clock time and app setting for relay consent. Use fictional text. Disable mobile data and disconnect external Wi-Fi internet while keeping Wi-Fi and Bluetooth radios enabled. Enable required Location services on older Android versions. Keep the app visible during each planned contact. Record whether A and C have ever had an approved direct application session; the key test requires **no A–C direct session**.

## Three-device exchange

1. Install on A, B and C. Create independent local identities and verify each contact identity using the reviewed identity procedure. Record fingerprints without storing private keys.
2. Disable relay consent on B. Queue A→C message M1 with known expiry, copy and hop budgets. Connect A↔B with matching authentication codes. Confirm B rejects relay storage, creates no relay-accepted acknowledgement and does not expose message plaintext.
3. Enable relay consent on B and set a small storage quota. Queue a fresh A→C message M2. Connect A↔B; verify B durably saves the encrypted envelope, decrements forwarding budgets according to the protocol and records A as the transfer peer. Disconnect both devices and force-stop/restart B.
4. Keep A offline. Connect B↔C with matching codes. Confirm C saves and decrypts exactly one M2 and generates a destination receipt only after durable save. Confirm B retains only the bounded receipt record needed for return.
5. Disconnect C and B. Connect B↔A later. Confirm A validates C's authenticated receipt and marks M2 delivered. Transport completion and B's relay acceptance alone must not mark destination delivery.
6. Repeat M2 contact to verify duplicate suppression, copy-budget exhaustion and no extra user-visible message. Test expired envelope and full quota rejection. Record attempts, persisted record counts and actual UI states without logging message bodies or keys.

## Four-device exchange

Repeat with A↔B, B↔C and C↔D contacts in that order, with no A↔D contact. After D saves/decrypts the message, return its authenticated receipt through D↔C, C↔B and B↔A. Force-stop one relay between contacts. Verify exact hop/copy accounting, quota decisions, duplicate suppression and final sender state.

## Battery and interruption checks

At high and low battery, record whether the app starts a user-requested session under the documented policy. Revoke a permission, disable a radio and rotate/background a phone during pending transfers; confirm the session stops and durable work resumes only after a new approved contact. Measure actual battery use separately; never infer it from a simulated energy model.

## Evidence to retain

Record each contact's start/end time, connected peer identities, consent state, pre/post budget values, persistent relay and receipt counts, final status on each phone, and failures. Keep redacted screenshots or diagnostic exports free of message bodies/private keys. Mark the gate passed only when the three-device and four-device exchanges, delayed receipt return and restart checks have real recorded results.
