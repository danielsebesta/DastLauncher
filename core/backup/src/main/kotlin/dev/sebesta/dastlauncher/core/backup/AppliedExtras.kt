package dev.sebesta.dastlauncher.core.backup

data class AppliedExtras(
    val widgets: List<WidgetPlacement>?,
    val usageHistory: List<UsageRecord>?,
    val repairs: List<String>,
    val changedCounts: Map<BackupSection, Int>,
)
