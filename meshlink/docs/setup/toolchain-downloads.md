# Toolchain download queue

Authorized by the project owner on 2026-12-12. Windows BITS jobs named `MeshLink ...` download official vendor packages into the ignored workspace `.tools/installers/` directory. Jobs persist across development sessions and resume after network interruptions; downloads are not installations. The network is slow, so no completion time is promised.

Download manifest: Temurin JDK 17, Android command-line tools, Android Studio, Python 3.13, Docker Desktop and SDK Platform/Build Tools/Platform Tools. Git and Node are already available. Gradle is managed by the checked wrapper. Platform Tools 37.0.4 finished, matched the official checksum and were extracted locally; ADB runs. SDK Platform 35 and Build Tools 35.0.0 have resumable downloads; finish extraction/SDK configuration once JDK 17 is available. Backend Python packages/PostGIS images will be pinned when backend implementation begins.

From the repository root:

```powershell
# Show current BITS job states and progress:
.\meshlink\scripts\dev-downloads.ps1
# Create missing jobs without duplicating existing ones:
.\meshlink\scripts\dev-downloads.ps1 -Start
# Complete finished transfers and check available checksums/signatures:
.\meshlink\scripts\dev-downloads.ps1 -Finalize
```

The script never launches installers, deletes jobs or changes Windows security/virtualisation settings. Do not run a package that fails verification. Android command-line tools 19.0 matched Google's vendor repository SHA1 and were extracted locally. Python 3.13.17 was signature-verified, installed per-user and its runtime/pip were checked. JDK, SDK platform/build tools, Android Studio and Docker remain in the download queue. Signed Python/Docker installers show signer information during finalization. Installer versions and source URLs are recorded in `scripts/dev-downloads.json`.

Official sources:
- https://adoptium.net/temurin/releases/?arch=x64&os=windows&package=jdk&version=17
- https://developer.android.com/studio
- https://www.python.org/downloads/windows/
- https://docs.docker.com/desktop/setup/install/windows-install/

The computer-use workflow also opened the official Temurin download in Brave. Its Save modal could not be targeted by the UI tool; the owner completed that Save step and a partial `.crdownload` file was verified on Desktop. That browser download is separate from the managed BITS queue and should not be mistaken for a verified installation.
