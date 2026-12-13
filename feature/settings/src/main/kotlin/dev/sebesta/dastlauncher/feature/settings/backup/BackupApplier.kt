package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ImportPlan

/**
 * Writes a confirmed plan into the stores. It runs only after "Replace": the import never applies on its own
 * (settings spec rules 56 and 58), and a write that fails must leave storage as it was, which is why keeping the copy
 * "Undo last import" restores from is the applier's job (rule 59).
 */
internal fun interface BackupApplier {
    /** Writes [plan]; throws when nothing could be written. */
    suspend fun apply(plan: ImportPlan)
}
