# Windows 11 setup

Update: official installer downloads are now managed through Windows BITS; see [toolchain-downloads.md](toolchain-downloads.md). GitHub CI can build independently of the incomplete local downloads. Root `npm test` is also available as a convenience wrapper.

Install Git, Android Studio and a JDK 17 from their official distributors. This session found Git and Node, but no installed Java/ADB/Gradle/Android Studio on PATH. Python's WindowsApps alias is not proof of a Python runtime. No Python dependency is required for this Android milestone.

In Android Studio SDK Manager install Android SDK Platform 35, Build Tools 35.0.0, Platform Tools and Command-line Tools (latest). Accept SDK licenses after reviewing the terms. Configure Gradle JDK 17. Do not place signing keys in the repository.

```powershell
git --version
java -version
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
$env:Path = "$env:ANDROID_HOME\platform-tools;$env:Path"
adb version
# From meshlink\apps\android:
.\gradlew.bat --version
.\gradlew.bat :core:protocol:test :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
adb devices -l
adb -s PHONE_SERIAL install -r .\app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat :app:connectedDebugAndroidTest
```

The wrapper downloads Gradle 8.11.1 with checksum verification. Gradle needs internet for first dependency resolution; this is different from runtime offline messaging. If SDK discovery fails, set ANDROID_HOME or configure local.properties through Android Studio. If Java is unavailable, set JAVA_HOME to the JDK root and add its bin directory to PATH. If downloads time out, use an approved network and retry; never disable TLS verification.

No backend, dashboard, database server or simulator runtime is implemented yet. Do not run invented Docker/npm/Python startup commands. Python venv, Node package manager and Docker/PostGIS setup will be introduced with actual services at their milestones. Node is used only for repository inspection checks now.
