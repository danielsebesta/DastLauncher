package dev.sebesta.dastlauncher.data.backup

data class SkippedItem(
    val section: BackupSection,
    val reason: SkipReason,
    val packageName: String,
)
