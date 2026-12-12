package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/** "Work apps are paused": what a tap on a paused work app asks (app index spec rule 45). */
@Composable
internal fun PausedWorkDialog(
    app: AppEntry,
    onTurnOn: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_paused_title)) },
        text = { Text(stringResource(R.string.home_paused_message, app.label)) },
        confirmButton = { TextButton(onClick = onTurnOn) { Text(stringResource(R.string.home_paused_turn_on)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.home_paused_cancel)) } },
    )
}

@Preview
@Composable
private fun PausedWorkDialogPreview() {
    DastLauncherTheme {
        PausedWorkDialog(app = PreviewData.apps.first { it.label == "Teams" }, onTurnOn = {}, onDismiss = {})
    }
}
