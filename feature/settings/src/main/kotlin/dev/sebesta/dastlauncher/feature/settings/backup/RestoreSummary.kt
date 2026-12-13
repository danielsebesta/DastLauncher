package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.ImportCounts
import java.time.LocalDate

/**
 * What the confirmation says before anything is written: the file's own header, the theme and dim it carries, every
 * section with what it would change, and everything the import already knows it will not take (rules 54-56).
 *
 * @param writtenOn the date the file says it was written, shown as the phone's locale formats it.
 * @param appVersion the launcher version that wrote the file.
 * @param invalidSections sections whose text did not read: the import skips them and the report names them (rule 58).
 * @param missing references the file makes to things this phone does not have (rule 54).
 * @param skippedCount items the plan already drops, per rule 57.
 */
@Immutable
internal data class RestoreSummary(
    val writtenOn: LocalDate,
    val appVersion: String,
    val sections: List<RestoreSection>,
    val theme: RestoreTheme,
    val dimPercent: Int,
    val invalidSections: List<BackupSection>,
    val warnings: List<BackupNote>,
    val missing: ImportCounts,
    val skippedCount: Int,
) {
    /** The sections "Replace" writes; empty means there is nothing to write and the button waits. */
    val selectedSections: List<BackupSection>
        get() = sections.filter { it.isSelected }.map { it.section }

    val canRestore: Boolean
        get() = sections.any { it.isSelected }

    /** True when the plan changes nothing, so the confirmation says so instead of counting zeroes. */
    val changesNothing: Boolean
        get() = sections.all { it.changedCount == 0 }
}
