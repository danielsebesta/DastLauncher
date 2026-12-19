package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.feature.settings.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** A count of changes as the confirmation reads it: "No change", or the number with its plural. */
@Composable
@ReadOnlyComposable
internal fun changesText(count: Int): String =
    if (count == 0) {
        stringResource(R.string.backup_changes_none)
    } else {
        pluralStringResource(R.plurals.backup_changes_count, count, count)
    }

/** The date the file says it was written, formatted for the language the app is showing. */
internal fun writtenOnText(writtenOn: LocalDate, locale: Locale): String =
    writtenOn.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))

/** A note the codec made, in the user's language; a text this version does not know stays as it came. */
@Composable
@ReadOnlyComposable
internal fun noteText(note: BackupNote): String = when (note) {
    BackupNote.NewerVersion -> stringResource(R.string.backup_note_newer_version)
    BackupNote.AppsMayBeInstalling -> stringResource(R.string.backup_note_apps_may_be_installing)
    BackupNote.SearchButtonRepaired -> stringResource(R.string.backup_note_search_button_repaired)
    BackupNote.LabelsRepaired -> stringResource(R.string.backup_note_labels_repaired)
    is BackupNote.Raw -> note.text
}

/** Why an item was left out of a restore (settings spec rule 57). */
@Composable
@ReadOnlyComposable
internal fun skipReasonText(reason: SkipReason): String = when (reason) {
    SkipReason.MISSING_APP -> stringResource(R.string.backup_skip_missing_app)
    SkipReason.MISSING_ICON_PACK -> stringResource(R.string.backup_skip_missing_icon_pack)
    SkipReason.MISSING_WORK_PROFILE -> stringResource(R.string.backup_skip_missing_work_profile)
    SkipReason.MISSING_SHORTCUT -> stringResource(R.string.backup_skip_missing_shortcut)
}

/** The line under the two rows. */
@Composable
@ReadOnlyComposable
internal fun noticeText(notice: BackupNotice): String = when (notice) {
    is BackupNotice.Exported -> stringResource(R.string.backup_exported, notice.fileName)
    BackupNotice.ExportFailed -> stringResource(R.string.backup_export_failed)
    BackupNotice.PickerMissing -> stringResource(R.string.backup_picker_missing)
    BackupNotice.SettingsReset -> stringResource(R.string.backup_reset_done)
}

/** What the progress row says while the page waits, or null when it is not waiting. */
@StringRes
internal fun BackupStep.progressLabel(): Int? = when (this) {
    BackupStep.Exporting -> R.string.backup_progress_exporting
    BackupStep.Reading -> R.string.backup_progress_reading
    BackupStep.Applying -> R.string.backup_progress_applying
    else -> null
}
