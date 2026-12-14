package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable

/**
 * Everything the backup page shows: the step it is in and the line under its rows.
 *
 * @param step what is drawn over the two rows, from a system picker coming back to the report of a restore.
 * @param notice the line under the rows, or null when there is nothing to say.
 */
@Immutable
internal data class BackupUiState(
    val step: BackupStep = BackupStep.Idle,
    val notice: BackupNotice? = null,
) {
    /** True while a file is read or written, or settings are reset: the rows wait and Back does nothing. */
    val isBusy: Boolean
        get() = step == BackupStep.Exporting ||
            step == BackupStep.Reading ||
            step == BackupStep.Applying ||
            step == BackupStep.ConfirmReset
}
