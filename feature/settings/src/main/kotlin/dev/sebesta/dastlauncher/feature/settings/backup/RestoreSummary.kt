package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import java.time.LocalDate

@Immutable
internal data class RestoreSummary(
    val writtenOn: LocalDate,
    val appVersion: String,
    val sections: List<RestoreSection>,
    val theme: RestoreTheme,
    val pureBlack: Boolean,
    val dimPercent: Int,
    val invalidSections: List<BackupSection>,
    val warnings: List<BackupNote>,
    val missing: ImportCounts,
    val skippedCount: Int,
) {
    val selectedSections: List<BackupSection>
        get() = sections.filter { it.isSelected }.map { it.section }

    val canRestore: Boolean
        get() = sections.any { it.isSelected }

    val changesNothing: Boolean
        get() = sections.all { it.changedCount == 0 }

    fun withSelection(chosen: Set<BackupSection>): RestoreSummary =
        copy(sections = sections.map { it.copy(isSelected = it.section in chosen) })
}
