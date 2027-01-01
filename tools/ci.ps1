[CmdletBinding()]
param(
    [Parameter()]
    [ValidateSet('lint', 'a', 'b', 'c', 'd', 'all')]
    [string]$Shard = 'all',
    [Parameter()]
    [switch]$FastFail
)

$ErrorActionPreference = 'Stop'

$RepoRoot = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $RepoRoot 'gradlew.bat'))) {
    Write-Host "ci.ps1: gradlew.bat not found under '$RepoRoot'. Run from a full checkout." -ForegroundColor Red
    exit 2
}

$env:CI = 'true'

if (-not $env:ANDROID_HOME) {
    $localProps = Join-Path $RepoRoot 'local.properties'
    $hasSdkDir = $false
    if (Test-Path $localProps) {
        $hasSdkDir = [bool](Select-String -Path $localProps -Pattern '^\s*sdk\.dir\s*=' -Quiet)
    }
    if (-not $hasSdkDir) {
        Write-Host 'ci.ps1: no Android SDK configured.' -ForegroundColor Red
        Write-Host 'Set ANDROID_HOME to your SDK root, or add sdk.dir to local.properties in the repo root (git-ignored), e.g.:'
        Write-Host '  $env:ANDROID_HOME = "<path-to-Android-Sdk>"'
        exit 2
    }
}

$Shards = [ordered]@{
    'lint'  = @('detekt', 'spotlessCheck', 'lintDebug', '--stacktrace')
    'a'     = @(':app:testDebugUnitTest', ':feature:home:testDebugUnitTest', ':core:ui:testDebugUnitTest', ':app:assembleDebug', ':app:compileReleaseKotlin', ':benchmark:assemble', '--stacktrace')
    'b'     = @(':core:designsystem:testDebugUnitTest', ':feature:apppopup:testDebugUnitTest', ':feature:glance:testDebugUnitTest', ':feature:mediacard:testDebugUnitTest', ':feature:usagebreaker:testDebugUnitTest', ':data:media:testDebugUnitTest', ':data:notifications:testDebugUnitTest', '--stacktrace')
    'c'     = @(':feature:search:testDebugUnitTest', ':feature:settings:testDebugUnitTest', ':data:search:testDebugUnitTest', '--stacktrace')
    'd'     = @(':core:common:testDebugUnitTest', ':core:datastore:testDebugUnitTest', ':core:gestures:test', ':core:model:test', ':data:apps:testDebugUnitTest', ':data:backup:test', ':data:icons:testDebugUnitTest', ':data:library:testDebugUnitTest', ':data:settings:testDebugUnitTest', ':data:shortcuts:testDebugUnitTest', ':data:usage:testDebugUnitTest', ':data:usagebreaker:testDebugUnitTest', ':data:widgets:test', ':feature:widgets:testDebugUnitTest', '--stacktrace')
}

if ($Shard -eq 'all') {
    $toRun = @($Shards.Keys)
} else {
    $toRun = @($Shard)
}

$gradlew = Join-Path $RepoRoot 'gradlew.bat'
$results = @()

Push-Location $RepoRoot
try {
    foreach ($name in $toRun) {
        $tasks = $Shards[$name]
        Write-Host ''
        Write-Host "=== shard $name : ./gradlew $($tasks -join ' ') ===" -ForegroundColor Cyan
        $watch = [System.Diagnostics.Stopwatch]::StartNew()
        & $gradlew @tasks
        $code = $LASTEXITCODE
        if ($code -eq 0 -and $name -eq 'a') {
            Write-Host '--- merged manifest check : android.permission.INTERNET must never appear ---' -ForegroundColor Cyan
            $manifestCheck = Join-Path $RepoRoot 'tools\check-merged-manifest.ps1'
            if (Test-Path $manifestCheck) {
                & $manifestCheck
                $manifestCode = $LASTEXITCODE
            } else {
                Write-Host "ci.ps1: merged manifest check script not found: '$manifestCheck'." -ForegroundColor Red
                $manifestCode = 2
            }
            if ($manifestCode -ne 0) {
                Write-Host "--- merged manifest check : FAIL (exit $manifestCode) ---" -ForegroundColor Red
                $code = $manifestCode
            } else {
                Write-Host '--- merged manifest check : PASS ---' -ForegroundColor Green
            }
        }
        if ($code -eq 0 -and $name -eq 'lint') {
            Write-Host '--- translation check : python tools/check-translations.py ---' -ForegroundColor Cyan
            python tools/check-translations.py
            $translationCode = $LASTEXITCODE
            if ($translationCode -eq 0) {
                python -m unittest discover -s tools/tests
                $translationCode = $LASTEXITCODE
            }
            if ($translationCode -ne 0) {
                Write-Host "--- translation check : FAIL (exit $translationCode) ---" -ForegroundColor Red
                $code = $translationCode
            } else {
                Write-Host '--- translation check : PASS ---' -ForegroundColor Green
            }
        }
        $watch.Stop()
        $seconds = [math]::Round($watch.Elapsed.TotalSeconds, 1)
        if ($code -eq 0) {
            Write-Host "--- shard $name : PASS (${seconds}s) ---" -ForegroundColor Green
            $results += [pscustomobject]@{ Shard = $name; Result = 'PASS'; Seconds = $seconds }
        } else {
            Write-Host "--- shard $name : FAIL (exit $code, ${seconds}s) ---" -ForegroundColor Red
            $results += [pscustomobject]@{ Shard = $name; Result = 'FAIL'; Seconds = $seconds }
            if ($FastFail) { break }
        }
    }
} finally {
    Pop-Location
}

Write-Host ''
Write-Host '=== summary (sequential local run; ci.yml runs these in parallel) ==='
$total = 0.0
foreach ($r in $results) {
    Write-Host ("{0,-6} {1} {2}s" -f $r.Shard, $r.Result, $r.Seconds)
    $total += $r.Seconds
}
$failed = @($results | Where-Object { $_.Result -ne 'PASS' })
Write-Host ("total {0}s across {1} shard(s)" -f [math]::Round($total, 1), $results.Count)

if ($failed.Count -gt 0) {
    Write-Host ("ci.ps1: FAILED shard(s): {0}" -f (($failed | ForEach-Object { $_.Shard }) -join ', ')) -ForegroundColor Red
    exit 1
}
Write-Host 'ci.ps1: all selected shards PASS' -ForegroundColor Green
exit 0
