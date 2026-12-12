package dev.sebesta.dastlauncher.core.backup

data class StoredUsage(
    val kind: UsageKind,
    val key: String,
    val profile: StoredProfile,
    val profileSerial: Long,
    val score: Long,
    val lastUsedEpochMillis: Long,
)
