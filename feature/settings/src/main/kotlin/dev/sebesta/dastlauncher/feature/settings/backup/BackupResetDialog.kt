package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * Confirmation before "Reset all settings" (settings rule 41): favourites, folders, renames, hidden apps, icon
 * choices, widgets and usage history stay; only section-4 defaults are restored.
 */
@Composable
internal fun BackupResetDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_reset_title)) },
        text = { Text(stringResource(R.string.backup_reset_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.backup_reset_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.backup_reset_cancel))
            }
        },
    )
}

@Preview
@Composable
private fun BackupResetDialogPreview() {
    DastLauncherTheme {
        BackupResetDialog(onConfirm = {}, onDismiss = {})
    }
}
