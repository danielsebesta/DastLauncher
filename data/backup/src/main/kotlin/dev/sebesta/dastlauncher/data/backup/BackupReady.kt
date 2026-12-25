package dev.sebesta.dastlauncher.data.backup

data class BackupReady(
    val document: BackupDocument,
    val invalidSections: Set<BackupSection>,
    val missingSections: Set<BackupSection> = emptySet(),
    val keptSections: Set<BackupSection> = emptySet(),
) : BackupRead
