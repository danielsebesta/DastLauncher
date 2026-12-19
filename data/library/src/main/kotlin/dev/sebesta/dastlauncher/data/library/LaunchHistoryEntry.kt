package dev.sebesta.dastlauncher.data.library

data class LaunchHistoryEntry(
    val key: AppKey,
    val score: Double,
    val lastLaunchedMillis: Long,
)
