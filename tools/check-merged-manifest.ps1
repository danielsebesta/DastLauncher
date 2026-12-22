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

$required = @{
    'android.permission.REQUEST_DELETE_PACKAGES' = 'The app sheet uninstall (Intent.ACTION_DELETE) needs it on targetSdk 28+: the system UninstallerActivity otherwise finishes silently and no dialog appears.'
    'android.permission.health.READ_STEPS' = 'The Glance header asks for it when the user turns on Steps; without the declaration the request is refused silently.'
    'android.permission.READ_CALENDAR' = 'The Glance header asks for it when the user turns on "Next event"; without the declaration the request is refused silently and the event never shows.'
}
foreach ($permission in $required.Keys) {
    if ($permissions -notcontains $permission) {
        Write-Host "FAIL: $permission is missing from the merged manifest. $($required[$permission])" -ForegroundColor Red
        exit 1
    }
}

Write-Host 'PASS: android.permission.INTERNET absent, every required permission present in the merged debug manifest.' -ForegroundColor Green
exit 0
