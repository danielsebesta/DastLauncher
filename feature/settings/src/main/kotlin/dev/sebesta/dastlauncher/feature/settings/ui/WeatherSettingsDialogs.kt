package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

@Composable
internal fun WeatherSettingsDialogs(
    state: SettingsUiState,
    weather: WeatherSettingsState,
    choosingProvider: Boolean,
    onProviderChoosing: (Boolean) -> Unit,
    choosingToken: Boolean,
    onTokenChoosing: (Boolean) -> Unit,
    choosingUnit: Boolean,
    onUnitChoosing: (Boolean) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    if (choosingProvider) {
        AppPickerDialog(
            options = state.gestureAppOptions.distinctBy { it.packageName },
            onSelect = { option ->
                onProviderChoosing(false)
                onEvent(SettingsEvent.WeatherProviderSelected(option.packageName))
            },
            onDismiss = { onProviderChoosing(false) },
            title = stringResource(R.string.settings_weather_provider_title),
            leading = AppPickerLeadingChoice(stringResource(R.string.settings_weather_provider_any)) {
                onProviderChoosing(false)
                onEvent(SettingsEvent.WeatherProviderSelected(null))
            },
        )
    }
    if (choosingToken) {
        WeatherTokenDialog(
            hasToken = weather.hasToken,
            onSave = { token ->
                onTokenChoosing(false)
                onEvent(SettingsEvent.WeatherTokenChanged(token))
            },
            onDismiss = { onTokenChoosing(false) },
        )
    }
    if (choosingUnit) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_weather_unit_title),
            choices = WeatherUnit.entries.map { SettingsChoice(it, stringResource(it.labelRes())) },
            selected = weather.unit,
            onSelect = { unit ->
                onUnitChoosing(false)
                onEvent(SettingsEvent.WeatherUnitSelected(unit))
            },
            onDismiss = { onUnitChoosing(false) },
        )
    }
}
