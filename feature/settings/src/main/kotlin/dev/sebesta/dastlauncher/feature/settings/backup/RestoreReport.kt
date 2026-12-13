package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.SkippedItem

/**
 * What a finished restore reports: the sections it wrote with their counts, the items it skipped, the repairs it made
 * and the sections it could not read (settings spec rules 57-59 and 62). "Undo" belongs to the applier's own copy,
 * which this page does not hold.
 */
@Immutable
internal data class RestoreReport(
    val changed: List<RestoreSection>,
    val skipped: List<SkippedItem>,
    val missing: ImportCounts,
    val repairs: List<BackupNote>,
    val invalidSections: List<BackupSection>,
) {
    val wroteNothing: Boolean
        get() = changed.isEmpty()
}
