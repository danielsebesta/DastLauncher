package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId

internal data class LaunchMarks(
    val firstRunAt: Long,
    val launchedInstallTimes: Map<AppEntryId, Long> = emptyMap(),
) {
    override fun toString(): String =
        "LaunchMarks(firstRunAt=$firstRunAt, launchedCount=${launchedInstallTimes.size})"
}
