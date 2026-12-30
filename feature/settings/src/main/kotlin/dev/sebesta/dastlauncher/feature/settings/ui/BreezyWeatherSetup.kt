package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun BreezyWeatherSetup(waitingForWeather: Boolean) {
    if (!waitingForWeather) return
    var showGuide by rememberSaveable { mutableStateOf(false) }
    SettingsCardGroup {
        unindexed {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_weather_breezy_title),
                onClick = { showGuide = true },
                showChevron = true,
            )
        }
    }
    if (showGuide) BreezyWeatherSetupDialog(onClose = { showGuide = false })
}

@Composable
private fun BreezyWeatherSetupDialog(onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(stringResource(R.string.settings_weather_breezy_title)) },
        text = {
            Text(
                text = stringResource(
                    R.string.settings_weather_breezy_setup,
                    stringResource(R.string.settings_weather_provider_any),
                ),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(stringResource(android.R.string.ok)) }
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun BreezyWeatherSetupPreview() {
    DastLauncherTheme { BreezyWeatherSetup(waitingForWeather = true) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun BreezyWeatherSetupDialogPreview() {
    DastLauncherTheme { BreezyWeatherSetupDialog(onClose = {}) }
}
