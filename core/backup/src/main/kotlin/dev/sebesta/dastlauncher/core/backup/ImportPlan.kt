package dev.sebesta.dastlauncher.core.backup

data class ImportPlan(
    val warnings: List<String>,
    val counts: ImportCounts,
    val skipped: List<SkippedItem>,
    val invalidSections: Set<BackupSection>,
    val applied: AppliedBackup,
    val extras: AppliedExtras,
)
