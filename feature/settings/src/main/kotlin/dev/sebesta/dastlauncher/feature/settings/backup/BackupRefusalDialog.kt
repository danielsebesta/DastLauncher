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
 * Why nothing changed, with the way on when another file could work (settings spec rules 52 and 53). A refused file
 * names its reason; the page's rows stay behind the dialog.
 */
@Composable
internal fun BackupRefusalDialog(
    refusal: BackupRefusal,
    onChooseAnotherFile: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.backup_refusal_title)) },
        text = { Text(text = stringResource(refusal.message)) },
        confirmButton = {
            if (refusal.canChooseAnotherFile) {
                TextButton(onClick = onChooseAnotherFile) {
                    Text(text = stringResource(R.string.backup_refusal_choose_another))
                }
            } else {
                TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.backup_refusal_close)) }
            }
        },
        dismissButton = if (refusal.canChooseAnotherFile) {
            { TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.backup_refusal_close)) } }
        } else {
            null
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun BackupRefusalDialogPreview() {
    DastLauncherTheme {
        BackupRefusalDialog(refusal = BackupRefusal.WRONG_FORMAT, onChooseAnotherFile = {}, onDismiss = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun BackupRefusalDialogOtherInstallPreview() {
    DastLauncherTheme {
        BackupRefusalDialog(refusal = BackupRefusal.OTHER_INSTALL, onChooseAnotherFile = {}, onDismiss = {})
    }
}
