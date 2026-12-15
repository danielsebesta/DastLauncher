package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The confirmation a slash command asks for before it runs (parity S12): the command's name as the title and what
 * it does as the message. Confirm hands the command to the host; dismiss leaves everything as it was. No expressive
 * motion: this is a setting-like decision.
 */
@Composable
internal fun CommandConfirmDialog(
    command: SearchCommand,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.search_command_dialog_title, stringResource(command.titleRes())))
        },
        text = { Text(text = stringResource(command.descriptionRes())) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.search_command_run))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.search_command_cancel))
            }
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun CommandConfirmDialogPreview() {
    SearchPreviewTheme {
        CommandConfirmDialog(command = SearchCommand.ToggleRail, onConfirm = {}, onDismiss = {})
    }
}
