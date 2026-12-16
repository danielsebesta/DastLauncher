<#
.SYNOPSIS
    Local CI gate: mirrors .github/workflows/ci.yml shard for shard.

.DESCRIPTION
    Primary CI gate while GitHub Actions minutes are unavailable (private-repo
    minutes exhausted 2026-12-13; see the comment at the top of ci.yml).
    The command lists below are copied VERBATIM from ci.yml - keep them in sync
    when a module is added, removed or renamed (a stale task fails the whole
    shard at task-graph time). ci.yml carries a cross-reference back to here.
    Shard A already carries the assembleDebug coverage (:app:assembleDebug and
    :benchmark:assemble), so no extra assemble step is added. After shard a's
    Gradle run, tools\check-merged-manifest.ps1 audits the FINAL merged debug
    manifest and fails the shard if android.permission.INTERNET appears in it
    (AGENTS.md hard rule 2: a library could merge it in without any source
    manifest declaring it).

    On GitHub the shards run in parallel on separate runners. On this single
    machine they run SEQUENTIALLY - honestly the same shape as the pre-shard
    single job, just with a warm local Gradle cache (2-8 min warm versus
    11-22 min of GitHub execution). Default is to run every shard and report
    all results, like parallel jobs; pass -FastFail to stop at the first
    failure. The exit code mirrors the ci.yml aggregator job: any shard
    failure makes the script fail.

    Gradle home: this script deliberately uses the DEFAULT shared
    GRADLE_USER_HOME (~/.gradle) - the warm cache is the point, and the script
    runs one build at a time. Do not conflate with the isolated-home recipe
    in AGENTS.md ("Parallel agents"), which exists for concurrent agents /
    worktrees racing one shared cache and is NOT used here.

    The SDK is resolved via ANDROID_HOME, or via sdk.dir in the git-ignored
    local.properties, exactly as Gradle itself resolves it. No machine-specific
    path is baked into this script; if neither is set the script fails fast.

.PARAMETER Shard
    Which shard to run: lint, a, b, c, d, or all (default: all).

.PARAMETER FastFail
    Stop at the first failing shard instead of running the rest.

.EXAMPLE
    .\tools\ci.ps1
    .\tools\ci.ps1 -Shard lint
    .\tools\ci.ps1 -Shard b -FastFail
#>
[CmdletBinding()]
param(
    [Parameter()]
    [ValidateSet('lint', 'a', 'b', 'c', 'd', 'all')]
    [string]$Shard = 'all',
    [Parameter()]
    [switch]$FastFail
)

$ErrorActionPreference = 'Stop'

# Repo root is this script's parent directory (tools/..), regardless of caller cwd.
$RepoRoot = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $RepoRoot 'gradlew.bat'))) {
    Write-Host "ci.ps1: gradlew.bat not found under '$RepoRoot'. Run from a full checkout." -ForegroundColor Red
    exit 2
}

# CI=true semantics on the whole run: turns Android Lint warnings into errors,
# exactly as every ci.yml job sets it.
$env:CI = 'true'

# Fail fast unless Gradle can find the SDK the way it always does:
# ANDROID_HOME, or sdk.dir in the git-ignored local.properties.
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

# Shard command lists: VERBATIM from .github/workflows/ci.yml (keep in sync).
$Shards = [ordered]@{
    'lint'  = @('detekt', 'spotlessCheck', 'lintDebug', '--stacktrace')
    'a'     = @(':app:testDebugUnitTest', ':feature:home:testDebugUnitTest', ':core:ui:testDebugUnitTest', ':app:assembleDebug', ':benchmark:assemble', '--stacktrace')
    'b'     = @(':core:designsystem:testDebugUnitTest', ':feature:apppopup:testDebugUnitTest', ':feature:glance:testDebugUnitTest', ':feature:mediacard:testDebugUnitTest', ':feature:usagebreaker:testDebugUnitTest', ':data:media:testDebugUnitTest', ':data:notifications:testDebugUnitTest', '--stacktrace')
    'c'     = @(':feature:search:testDebugUnitTest', ':feature:settings:testDebugUnitTest', ':data:search:testDebugUnitTest', '--stacktrace')
    'd'     = @(':core:datastore:testDebugUnitTest', ':core:gestures:test', ':core:model:test', ':data:apps:testDebugUnitTest', ':data:backup:test', ':data:icons:testDebugUnitTest', ':data:library:testDebugUnitTest', ':data:settings:testDebugUnitTest', ':data:shortcuts:testDebugUnitTest', ':data:usage:testDebugUnitTest', ':data:usagebreaker:testDebugUnitTest', ':data:widgets:test', ':feature:widgets:testDebugUnitTest', '--stacktrace')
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
            # Merged-manifest guard: shard a built :app:assembleDebug, so the
            # merged debug manifest exists now. Fail the shard if INTERNET
            # merged in from any module or library (hard rule 2).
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
            # Translation completeness gate, mirroring the lint job's extra
            # step in ci.yml: every values-<lang> folder must carry the same
            # strings as the default values folder.
            Write-Host '--- translation check : python tools/check-translations.py ---' -ForegroundColor Cyan
            python tools/check-translations.py
            $translationCode = $LASTEXITCODE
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
# Aggregator semantics, mirroring the ci.yml "build" job: any non-success fails.
$failed = @($results | Where-Object { $_.Result -ne 'PASS' })
Write-Host ("total {0}s across {1} shard(s)" -f [math]::Round($total, 1), $results.Count)

if ($failed.Count -gt 0) {
    Write-Host ("ci.ps1: FAILED shard(s): {0}" -f (($failed | ForEach-Object { $_.Shard }) -join ', ')) -ForegroundColor Red
    exit 1
}
Write-Host 'ci.ps1: all selected shards PASS' -ForegroundColor Green
exit 0
