package dev.sebesta.dastlauncher.data.apps

import java.util.concurrent.TimeUnit

internal val NEW_TAG_DURATION_MS: Long = TimeUnit.DAYS.toMillis(3)

private const val INSTALL_TIME_SKEW_MS = 60_000L

internal fun isNew(firstInstallTime: Long, marks: LaunchMarks, launchedInstallTime: Long?, now: Long): Boolean =
    firstInstallTime > marks.firstRunAt &&
        firstInstallTime > 0 &&
        firstInstallTime <= now + INSTALL_TIME_SKEW_MS &&
        now - firstInstallTime < NEW_TAG_DURATION_MS &&
        launchedInstallTime != firstInstallTime
