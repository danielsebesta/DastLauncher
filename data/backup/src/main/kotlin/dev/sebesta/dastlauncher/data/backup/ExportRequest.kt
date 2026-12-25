package dev.sebesta.dastlauncher.data.backup

import java.time.LocalDate

data class ExportRequest(
    val appVersion: String,
    val writtenOn: LocalDate,
    val includeUsageHistory: Boolean,
    val settings: BackupSettings,
    val webSearch: WebSearchChoice,
    val stored: StoredLauncherData,
    val includeNfcTags: Boolean = false,
)
