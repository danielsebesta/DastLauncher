package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherSettingsState
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun WeatherSettingsGroup(
    state: SettingsUiState,
    weather: WeatherSettingsState,
    onEvent: (SettingsEvent) -> Unit,
) {
    var choosingProvider by rememberSaveable { mutableStateOf(false) }
    var choosingToken by rememberSaveable { mutableStateOf(false) }
    var choosingUnit by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading
    SettingsCardGroup {
        setting(SearchableSetting.Weather) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_weather_title),
                summary = weatherSummary(weather),
                checked = weather.enabled,
                onCheckedChange = { onEvent(SettingsEvent.WeatherEnabledChanged(it)) },
                enabled = enabled,
            )
        }
        if (weather.enabled) {
            unindexed {
                SettingsValueRow(
                    title = stringResource(R.string.settings_weather_provider_title),
                    value = weatherProviderLabel(weather.providerPackage, state.gestureAppOptions),
                    onClick = { choosingProvider = true },
                    enabled = enabled,
                )
            }
            unindexed {
                SettingsValueRow(
                    title = stringResource(R.string.settings_weather_token_title),
                    value = stringResource(
                        if (weather.hasToken) {
                            R.string.settings_weather_token_set
                        } else {
                            R.string.settings_weather_token_unset
                        },
                    ),
                    onClick = { choosingToken = true },
                    enabled = enabled,
                )
            }
            unindexed {
                SettingsValueRow(
                    title = stringResource(R.string.settings_weather_unit_title),
                    value = stringResource(weather.unit.labelRes()),
                    onClick = { choosingUnit = true },
                    enabled = enabled,
                )
            }
        }
    }
    WeatherSettingsDialogs(
        state = state,
        weather = weather,
        choosingProvider = choosingProvider,
        onProviderChoosing = { choosingProvider = it },
        choosingToken = choosingToken,
        onTokenChoosing = { choosingToken = it },
        choosingUnit = choosingUnit,
        onUnitChoosing = { choosingUnit = it },
        onEvent = onEvent,
    )
}

@Composable
private fun weatherSummary(weather: WeatherSettingsState): String {
    val snapshot = weather.snapshot
    return when {
        !weather.enabled -> stringResource(R.string.settings_weather_summary)
        snapshot == null -> stringResource(R.string.settings_weather_waiting)
        snapshot.isFresh(System.currentTimeMillis()) -> stringResource(R.string.settings_weather_fresh)
        else -> stringResource(R.string.settings_weather_outdated)
    }
}

@Composable
private fun weatherProviderLabel(packageName: String?, options: List<GestureAppOption>): String {
    if (packageName == null) return stringResource(R.string.settings_weather_provider_any)
    return options.firstOrNull { it.packageName == packageName }?.label ?: packageName
}

@Preview(widthDp = 360)
@Composable
private fun WeatherSettingsGroupPreview() {
    DastLauncherTheme {
        WeatherSettingsGroup(
            state = SettingsPreviewData.glance,
            weather = WeatherSettingsState(enabled = true),
            onEvent = {},
        )
    }
}
