param(
    [Parameter(Mandatory = $true)][string]$PhoneA,
    [Parameter(Mandatory = $true)][string]$PhoneB,
    [string]$Apk = (Join-Path $PSScriptRoot '..\apps\android\app\build\outputs\apk\debug\app-debug.apk'),
    [string]$Adb
)
$ErrorActionPreference = 'Stop'
if ($PhoneA -eq $PhoneB) { throw 'Choose two different physical-device serials.' }
$apkPath = (Resolve-Path -LiteralPath $Apk).Path
if (-not $Adb) {
    $command = Get-Command adb -ErrorAction SilentlyContinue
    if ($command) { $Adb = $command.Source }
    else {
        $workspaceRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
        $candidates = @(
            (Join-Path $workspaceRoot '.tools\android-sdk\platform-tools\adb.exe'),
            (Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe')
        )
        $Adb = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
    }
}
if (-not $Adb -or -not (Test-Path -LiteralPath $Adb)) { throw 'ADB is unavailable. Install Android SDK Platform Tools or pass -Adb with its path.' }
foreach ($serial in @($PhoneA, $PhoneB)) {
    $state = & $Adb -s $serial get-state 2>&1
    if ($LASTEXITCODE -ne 0 -or ($state | Out-String).Trim() -ne 'device') {
        throw "Phone $serial is not authorized/online. Connect USB and approve the debugging prompt on that phone."
    }
    $model = & $Adb -s $serial shell getprop ro.product.model
    $version = & $Adb -s $serial shell getprop ro.build.version.release
    Write-Output "Ready: $serial / $model / Android $version"
}
Write-Output ('Identical APK SHA256 for both phones: ' + (Get-FileHash -LiteralPath $apkPath -Algorithm SHA256).Hash)
foreach ($serial in @($PhoneA, $PhoneB)) {
    & $Adb -s $serial install -r $apkPath
    if ($LASTEXITCODE -ne 0) { throw "Installation failed on $serial. A different signing key may be installed. No app data was automatically erased; see docs/setup/two-phones.md." }
    & $Adb -s $serial shell am start -n org.meshlink.app/.MainActivity
    if ($LASTEXITCODE -ne 0) { throw "Application launch failed on $serial." }
}
Write-Output 'Installed and launched the same APK on both selected devices. This is NOT proof of message delivery.'
Write-Output 'Compare Nearby authentication codes in person, approve on both phones, then perform the offline exchange checklist.'
