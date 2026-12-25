package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable

@Immutable
internal data class BackupUiState(
    val step: BackupStep = BackupStep.Idle,
    val notice: BackupNotice? = null,
    val canUndoImport: Boolean = false,
) {
    val isBusy: Boolean
        get() = step == BackupStep.Exporting ||
            step == BackupStep.Reading ||
            step == BackupStep.Applying ||
            step == BackupStep.ConfirmReset
}
