package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The note shown the first time typed text would leave for one engine (rules 59a and 65). Confirm sends it; cancel
 * keeps it on the device. No expressive motion: this is a setting-like decision.
 */
@Composable
internal fun WebPrivacyDialog(
    engineName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.search_privacy_title)) },
        text = { Text(text = stringResource(R.string.search_privacy_message, engineName)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = stringResource(R.string.search_privacy_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.search_privacy_cancel))
            }
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun WebPrivacyDialogPreview() {
    SearchPreviewTheme {
        WebPrivacyDialog(engineName = "DuckDuckGo", onConfirm = {}, onDismiss = {})
    }
}
