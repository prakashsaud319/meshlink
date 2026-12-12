# Android development

Open `apps/android` in Android Studio. JDK 17, SDK 35, Kotlin Android 2.4.10, AGP 8.9.2 and Gradle 8.11.1 are pinned. See windows.md for build commands and [two-phones.md](two-phones.md) for exact installation instructions. The wrapper files are committed; global Gradle is unnecessary.

On each owner-controlled test phone, enable Developer options and USB debugging; approve the computer's RSA prompt on the phone. Use `adb devices -l` to verify serials. Install the same debug APK on two phones with usable Google Play services. Emulator results are not physical radio evidence.

Enable Bluetooth/Wi-Fi, disable external internet, leave MeshLink visible, and start Nearby on both devices. For older Android versions enable Location services when required by Nearby discovery. Approve matching authentication codes on both devices. Open Chats without leaving the app. Session stops on app backgrounding and after 15 minutes.

If no peers appear, verify radios, permissions, matching app/protocol version and Play services. If a transfer stays pending, check the receiving phone and the approved session; do not interpret pending as delivered. Storage failure does not trigger deletion; restart to retry and retain data for diagnosis.
