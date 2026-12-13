package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * What the "New" tag needs to know beyond the system's list.
 *
 * @property firstRunAt when DastLauncher first ran; apps installed before, such as those restored during device setup,
 *   are never new.
 * @property launchedInstallTimes per entry, the install time it had when it was last launched from DastLauncher. A
 *   reinstall changes the install time, so the tag comes back; an update does not.
 */
internal data class LaunchMarks(
    val firstRunAt: Long,
    val launchedInstallTimes: Map<AppEntryId, Long> = emptyMap(),
) {
    /** Counts only: the identities held here name installed apps and must not reach a log line. */
    override fun toString(): String =
        "LaunchMarks(firstRunAt=$firstRunAt, launchedCount=${launchedInstallTimes.size})"
}
