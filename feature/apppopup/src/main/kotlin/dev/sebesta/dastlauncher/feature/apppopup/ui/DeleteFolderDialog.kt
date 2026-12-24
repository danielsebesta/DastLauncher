package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun DeleteFolderDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(text = stringResource(R.string.apppopup_delete))
            }
        },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.apppopup_cancel)) }
        },
        title = { Text(text = stringResource(R.string.apppopup_delete_folder)) },
        text = { Text(text = stringResource(R.string.apppopup_delete_folder_body)) },
    )
}

@Preview
@Composable
private fun DeleteFolderDialogPreview() {
    DastLauncherTheme {
        DeleteFolderDialog(onConfirm = {}, onDismiss = {})
    }
}
