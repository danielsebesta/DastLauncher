package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The hex field of the custom accent (customisation spec rule 13). A value that is not six hex digits shows an error
 * under the field and is not saved.
 */
@Composable
internal fun CustomAccentDialog(currentArgb: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(AccentHex.format(currentArgb)) }
    var showsError by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_accent_custom_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    showsError = false
                },
                label = { Text(text = stringResource(R.string.settings_accent_custom_hex_label)) },
                prefix = { Text(text = "#") },
                supportingText = if (showsError) {
                    { Text(text = stringResource(R.string.settings_accent_custom_hex_error)) }
                } else {
                    null
                },
                isError = showsError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val argb = AccentHex.parse(text)
                    if (argb == null) showsError = true else onSave(argb)
                },
            ) { Text(text = stringResource(R.string.settings_choice_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

@Preview
@Composable
private fun CustomAccentDialogPreview() {
    DastLauncherTheme { CustomAccentDialog(currentArgb = 0xFF1E88E5.toInt(), onSave = {}, onDismiss = {}) }
}
