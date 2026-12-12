package dev.sebesta.dastlauncher.core.backup

data class SkippedItem(
    val section: BackupSection,
    val reason: SkipReason,
    val packageName: String,
)
