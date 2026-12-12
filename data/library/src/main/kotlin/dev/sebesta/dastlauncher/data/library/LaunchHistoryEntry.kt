package dev.sebesta.dastlauncher.data.library

/**
 * One app's standing in the launch history: its [score] already decayed to the moment it was read, and when it was
 * last launched. The stored score is always the score as it stood at [lastLaunchedMillis].
 */
data class LaunchHistoryEntry(
    val key: AppKey,
    val score: Double,
    val lastLaunchedMillis: Long,
)
