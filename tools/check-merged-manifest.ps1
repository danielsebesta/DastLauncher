<#
.SYNOPSIS
    Fail if the merged debug manifest declares android.permission.INTERNET,
    or if it no longer declares android.permission.REQUEST_DELETE_PACKAGES.

.DESCRIPTION
    AGENTS.md hard rule 2: the app never declares INTERNET. The source
    manifests declare none, but a library AAR merged later could add one
    without touching app code, so the FINAL merged manifest is the thing
    to audit, not app/src/main/AndroidManifest.xml. This check prints
    every uses-permission found in the merged manifest, then fails if
    android.permission.INTERNET is among them.

    It also requires android.permission.REQUEST_DELETE_PACKAGES: since
    API 28 the system UninstallerActivity silently finishes (no dialog)
    when the caller targets API 28+ without it, which would break the
    app sheet's Uninstall action (Intent.ACTION_DELETE, user-confirmed
    by the system dialog; the permission itself is normal, no prompt).

    tools\ci.ps1 runs this check after shard a (:app:assembleDebug).
    Standalone it costs no Gradle run: point it at an already-built
    merged manifest (or at any copy, e.g. for a negative test).

    Exit codes: 0 = INTERNET absent and required permissions present,
    1 = INTERNET present or a required permission missing,
    2 = manifest not found.

.PARAMETER ManifestPath
    Merged manifest to audit. Default: the debug merged manifest under
    app\build\intermediates\merged_manifest\debug\processDebugMainManifest,
    relative to this script's repository root.

.EXAMPLE
    .\tools\check-merged-manifest.ps1
    .\tools\check-merged-manifest.ps1 -ManifestPath .\some\copy\AndroidManifest.xml
#>
[CmdletBinding()]
param(
    [Parameter()]
    [string]$ManifestPath
)

$ErrorActionPreference = 'Stop'

$RepoRoot = Split-Path -Parent $PSScriptRoot
if (-not $ManifestPath) {
    $ManifestPath = Join-Path $RepoRoot 'app\build\intermediates\merged_manifest\debug\processDebugMainManifest\AndroidManifest.xml'
}

if (-not (Test-Path $ManifestPath)) {
    Write-Host "check-merged-manifest: merged manifest not found: '$ManifestPath'." -ForegroundColor Red
    Write-Host 'Build it first, e.g. ./gradlew :app:processDebugMainManifest or :app:assembleDebug.'
    exit 2
}

$content = Get-Content -Raw -Path $ManifestPath
$permissions = @([regex]::Matches($content, '<uses-permission[^>]*android:name="([^"]+)"') |
    ForEach-Object { $_.Groups[1].Value })

Write-Host "check-merged-manifest: $ManifestPath"
Write-Host 'uses-permission declared in the merged debug manifest:'
if ($permissions.Count -eq 0) {
    Write-Host '  (none)'
} else {
    foreach ($permission in $permissions) {
        Write-Host "  $permission"
    }
}

if ($permissions -contains 'android.permission.INTERNET') {
    Write-Host 'FAIL: android.permission.INTERNET is present in the merged manifest. It must never appear (AGENTS.md hard rule 2).' -ForegroundColor Red
    Write-Host 'Find the source with the merger blame report (app\build\intermediates\manifest_merge_blame_file\debug\processDebugMainManifest\manifest-merger-blame-debug-report.txt) and remove it there, or at the app manifest with tools:node="remove".'
    exit 1
}

if ($permissions -notcontains 'android.permission.REQUEST_DELETE_PACKAGES') {
    Write-Host 'FAIL: android.permission.REQUEST_DELETE_PACKAGES is missing from the merged manifest. The app sheet uninstall (Intent.ACTION_DELETE) needs it on targetSdk 28+: the system UninstallerActivity otherwise finishes silently and no dialog appears.' -ForegroundColor Red
    Write-Host 'Declare it in app/src/main/AndroidManifest.xml (normal permission, no runtime prompt; the system dialog still asks the user).'
    exit 1
}

Write-Host 'PASS: android.permission.INTERNET absent, android.permission.REQUEST_DELETE_PACKAGES present in the merged debug manifest.' -ForegroundColor Green
exit 0
