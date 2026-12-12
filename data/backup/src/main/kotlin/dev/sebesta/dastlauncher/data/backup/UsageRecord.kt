package dev.sebesta.dastlauncher.data.backup

data class UsageRecord(
    val kind: UsageKind,
    val key: String,
    val profileKind: ProfileKind,
    val score: Long,
    val lastUsedEpochMillis: Long,
)
