package dev.sebesta.dastlauncher.core.backup

import java.time.LocalDate

data class BackupDocument(
    val formatVersion: Int,
    val appVersion: String,
    val writtenOn: LocalDate,
    val settings: BackupSettings,
    val webSearch: WebSearchChoice,
    val layout: BackupLayout,
    val usageHistory: List<UsageRecord>?,
)
