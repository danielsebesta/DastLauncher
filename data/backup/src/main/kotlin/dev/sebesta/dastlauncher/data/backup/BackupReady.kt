package dev.sebesta.dastlauncher.data.backup

/**
 * @param invalidSections sections whose JSON was present but not a valid object or list.
 * Their lists on [document] are empty, and an import skips the section instead of writing that empty list.
 */
data class BackupReady(
    val document: BackupDocument,
    val invalidSections: Set<BackupSection>,
) : BackupRead
