package dev.sebesta.dastlauncher.data.backup

/**
 * @param invalidSections sections whose JSON was present but not a valid object or list.
 * Their lists on [document] are empty, and an import skips the section instead of writing that empty list.
 * @param missingSections sections the file does not carry at all. They read as empty (or defaults), so
 * replacing one clears the current state; the import summary warns about that instead of hiding it.
 */
data class BackupReady(
    val document: BackupDocument,
    val invalidSections: Set<BackupSection>,
    val missingSections: Set<BackupSection> = emptySet(),
) : BackupRead
