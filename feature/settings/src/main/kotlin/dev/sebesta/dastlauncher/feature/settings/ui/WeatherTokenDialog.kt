package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun WeatherTokenDialog(
    hasToken: Boolean,
    onSave: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var token by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_weather_token_title)) },
        text = {
            OutlinedTextField(
                value = token,
                onValueChange = { token = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.settings_weather_token_title)) },
                supportingText = { Text(stringResource(R.string.settings_weather_token_summary)) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(token) }) {
                Text(stringResource(R.string.settings_weather_token_save))
            }
        },
        dismissButton = {
            if (hasToken) {
                TextButton(onClick = { onSave(null) }) {
                    Text(stringResource(R.string.settings_weather_token_clear))
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.settings_weather_cancel))
                }
            }
        },
    )
}

@Preview
@Composable
private fun WeatherTokenDialogPreview() {
    DastLauncherTheme {
        WeatherTokenDialog(hasToken = true, onSave = {}, onDismiss = {})
    }
}
