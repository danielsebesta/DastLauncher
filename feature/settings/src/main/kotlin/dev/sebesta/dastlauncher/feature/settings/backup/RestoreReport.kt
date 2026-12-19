package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import dev.sebesta.dastlauncher.data.backup.SkippedItem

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
