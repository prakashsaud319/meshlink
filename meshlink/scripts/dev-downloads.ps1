param([switch]$Start, [switch]$Finalize)
$ErrorActionPreference = 'Stop'
Import-Module BitsTransfer
$workspaceRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..'))
$downloadRoot = Join-Path $workspaceRoot '.tools\installers'
$manifest = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'dev-downloads.json') -Raw | ConvertFrom-Json
if ($Start) {
    New-Item -ItemType Directory -Force -Path $downloadRoot | Out-Null
    foreach ($item in $manifest) {
        $name = 'MeshLink ' + $item.name
        $destination = Join-Path $downloadRoot $item.file
        $existing = Get-BitsTransfer | Where-Object DisplayName -eq $name
        if (-not $existing -and -not (Test-Path -LiteralPath $destination)) {
            Start-BitsTransfer -Source $item.url -Destination $destination -Asynchronous -DisplayName $name -Priority $item.priority | Out-Null
        }
    }
}
if ($Finalize) {
    foreach ($job in @(Get-BitsTransfer | Where-Object { $_.DisplayName -like 'MeshLink *' -and $_.JobState -eq 'Transferred' })) {
        Complete-BitsTransfer -BitsJob $job
    }
    foreach ($item in $manifest) {
        $file = Join-Path $downloadRoot $item.file
        if (-not (Test-Path -LiteralPath $file)) { continue }
        if ($item.sha256) {
            $actual = (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash
            if ($actual -ne $item.sha256) { throw "Checksum mismatch: $($item.file). Do not execute it." }
            Write-Output "SHA256 verified: $($item.file)"
        } elseif ($item.sha1) {
            $actual = (Get-FileHash -LiteralPath $file -Algorithm SHA1).Hash
            if ($actual -ne $item.sha1) { throw "Vendor checksum mismatch: $($item.file). Do not execute it." }
            Write-Output "Official repository SHA1 verified: $($item.file)"
        } elseif ($item.file.EndsWith('.exe')) {
            $signature = Get-AuthenticodeSignature -LiteralPath $file
            if ($signature.Status -ne 'Valid') { throw "Invalid signature: $($item.file). Do not execute it." }
            Write-Output "Signed installer: $($item.file) — $($signature.SignerCertificate.Subject)"
        } else {
            Write-Output "Downloaded but vendor checksum still needs verification: $($item.file)"
        }
    }
}
Get-BitsTransfer | Where-Object DisplayName -like 'MeshLink *' | Select-Object DisplayName,JobState,BytesTransferred,BytesTotal,ErrorDescription | Format-Table -AutoSize
Write-Output "Local destination: $downloadRoot"
Write-Output 'These are download jobs, not completed installations. No installer is automatically executed.'
