package dev.sebesta.dastlauncher.core.inbox

/** One app-sheet card. Silent entries are listed separately by [AppSheet]. */
data class SheetEntry(
    val key: String,
    val title: String,
    val body: String,
    val postedAtMillis: Long,
    val clearable: Boolean,
    val progress: ProgressReport?,
)
