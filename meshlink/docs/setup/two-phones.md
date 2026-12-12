# Install and verify on two physical Android phones

Use two owner-controlled phones running Android 8.0/API 26 or newer with Bluetooth, Wi-Fi and working Google Play services. AOSP-only phones without Play services are not supported by this transport. Use fictional messages only: application-level end-to-end identity/receipt security is unfinished. Emulator tests do not verify radios.

## Build or retrieve one APK

Open `meshlink/apps/android/` in Android Studio, choose JDK 17, install SDK Platform 35, Build Tools 35.0.0 and Platform Tools. From the repository root:

```powershell
cd meshlink\apps\android
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug
```

Application APK: `meshlink/apps/android/app/build/outputs/apk/debug/app-debug.apk`. Alternatively download `meshlink-debug-apk` from a successful Actions run for the Kotlin foundation branch and extract its ZIP. Use the same extracted APK for both phones. The instrumentation-test APK is a separate testing artifact, not the application installer.

Verified CI APK for source `0719fa8`: [download artifact](https://github.com/prakashsaud319/meshlink/actions/runs/48985217925/artifacts/16621970223). A local copy is `.tools/ci/final/meshlink-debug-apk/app-debug.apk` at repository root. SHA-256: `2a52ce96f6fd1b44e0fc4b2270dd0f6aae3d9093a2fdc0e3509a7f0087def520`.

## Connect and install

On each phone enable Developer options and USB debugging yourself, connect a data-capable USB cable, and approve this computer's RSA prompt. If Windows does not detect a phone, install its manufacturer's USB driver. From the repository root after adding Platform Tools to PATH:

```powershell
adb version
adb devices -l
# Replace SERIAL_A and SERIAL_B with the actual, different device serials above:
.\meshlink\scripts\install-on-two-phones.ps1 -PhoneA SERIAL_A -PhoneB SERIAL_B
# If you retrieved a CI APK elsewhere:
.\meshlink\scripts\install-on-two-phones.ps1 -PhoneA SERIAL_A -PhoneB SERIAL_B -Apk C:\path\to\app-debug.apk
```

The script checks that both phones are online before installation, prints device models/Android versions and APK SHA-256, then installs and launches. It does not erase data, change radio settings, approve Android permissions or fabricate connections. For manual installation:

```powershell
adb -s SERIAL_A install -r .\meshlink\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s SERIAL_B install -r .\meshlink\apps\android\app\build\outputs\apk\debug\app-debug.apk
adb -s SERIAL_A shell am start -n org.meshlink.app/.MainActivity
adb -s SERIAL_B shell am start -n org.meshlink.app/.MainActivity
```

If installation reports `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, an older APK was signed with a different debug key. CI debug keys may differ between runs. Do not automatically uninstall an existing installation: that erases its local profile/history. Use the same previously installed signing key or an explicitly disposable test installation. Both phones need the identical new test APK for this exercise.

## Verify real offline communication

1. Create independent local profiles. New profiles open Nearby setup.
2. Enable Bluetooth and Wi-Fi on both phones. Disconnect Wi-Fi from internet and disable mobile data; leave the local radios on. On Android 12L and earlier, enable Location services if the app explains they are needed for discovery. The app does not read coordinates.
3. Keep MeshLink visible on both phones. Tap **Start nearby session** and grant the version-specific permissions. A denied or permanently denied permission leaves local history/drafts usable; review app permissions to retry.
4. Wait for a real discovered device alias. On one phone tap **Request connection**. Compare the actual authentication digits on both screens in person. Reject a mismatch; approve only matching codes on both phones.
5. Wait for **Approved direct protocol session**. Open **Chats** while keeping the app foregrounded, choose the saved peer and queue a unique fictional message, for example `TEST A-to-B 001 नमस्ते`.
6. Confirm the exact text appears on B as received. Confirm A changes from awaiting a receipt to **Destination saved message**. A completed transport payload alone must not change this state. This is not a human read acknowledgement.
7. Repeat B-to-A with a different message. In **More**, inspect actual pending counts, completed transport-payload count, rejected-frame count, last exchange and bounded local event history. Events contain no private message bodies.
8. Disconnect, queue a message, close/reopen the app and confirm the queue persists. Start another approved session and confirm delivery with no duplicate display.

Sessions stop on app backgrounding/rotation, permission/radio failures or after 15 minutes; restart explicitly. Do not expect background or multi-hop delivery. Record both phone models, OS/Play services versions, APK hash, test time, external-network state and actual outcomes in `docs/testing/physical-devices.md`. Do not mark the physical gate passed based on installation, a build or an emulator result.

## Instrumented storage/session checks

With a test device/emulator connected, from `meshlink/apps/android`:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Controller/storage tests use isolated database/preference names and a fake transport confined to `androidTest`; the launch test opens the actual activity without starting radios. They exercise persistence and controller behavior; they do not exercise real Nearby radio communication.
