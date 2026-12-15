package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import dev.sebesta.dastlauncher.feature.settings.R

/** Why the picked font file was refused, with the way out (parity C8). */
@Composable
internal fun FontImportErrorDialog(reason: FontImportResult.Rejection, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_font_error_title)) },
        text = { Text(text = stringResource(reason.messageRes())) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_font_error_close)) }
        },
    )
}

@StringRes
private fun FontImportResult.Rejection.messageRes(): Int = when (this) {
    FontImportResult.Rejection.TooLarge -> R.string.settings_font_error_too_large
    FontImportResult.Rejection.NotAFont -> R.string.settings_font_error_not_a_font
    FontImportResult.Rejection.Unreadable -> R.string.settings_font_error_unreadable
}

@Preview
@Composable
private fun FontImportErrorDialogPreview() {
    DastLauncherTheme {
        FontImportErrorDialog(reason = FontImportResult.Rejection.NotAFont, onDismiss = {})
    }
}
