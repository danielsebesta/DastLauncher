package dev.sebesta.dastlauncher.data.apps

import java.util.concurrent.TimeUnit

internal val NEW_TAG_DURATION_MS: Long = TimeUnit.DAYS.toMillis(3)

// PackageManager and the wall clock disagree by a little around an install; only a report further ahead than
// this is a broken clock, not an app installed a moment ago.
private const val INSTALL_TIME_SKEW_MS = 60_000L

/**
 * The "New" tag: first installed after DastLauncher's first run, in the last 3 days, and not launched since.
 * An install time at or before the epoch, or implausibly far in the future, is a broken report, not a new app.
 */
internal fun isNew(firstInstallTime: Long, marks: LaunchMarks, launchedInstallTime: Long?, now: Long): Boolean =
    firstInstallTime > marks.firstRunAt &&
        firstInstallTime > 0 &&
        firstInstallTime <= now + INSTALL_TIME_SKEW_MS &&
        now - firstInstallTime < NEW_TAG_DURATION_MS &&
        launchedInstallTime != firstInstallTime
