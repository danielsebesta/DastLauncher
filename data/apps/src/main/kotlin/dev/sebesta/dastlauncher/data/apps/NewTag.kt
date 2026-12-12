package dev.sebesta.dastlauncher.data.apps

import java.util.concurrent.TimeUnit

internal val NEW_TAG_DURATION_MS: Long = TimeUnit.DAYS.toMillis(3)

/** The "New" tag: first installed after DastLauncher's first run, in the last 3 days, and not launched since. */
internal fun isNew(firstInstallTime: Long, marks: LaunchMarks, launchedInstallTime: Long?, now: Long): Boolean =
    firstInstallTime > marks.firstRunAt &&
        now - firstInstallTime < NEW_TAG_DURATION_MS &&
        launchedInstallTime != firstInstallTime
