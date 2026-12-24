package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.DestructiveConfirmDialog

@Composable
internal fun BackupResetDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DestructiveConfirmDialog(
        title = stringResource(R.string.backup_reset_title),
        body = stringResource(R.string.backup_reset_body),
        confirmLabel = stringResource(R.string.backup_reset_confirm),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun BackupResetDialogPreview() {
    DastLauncherTheme {
        BackupResetDialog(onConfirm = {}, onDismiss = {})
    }
}
