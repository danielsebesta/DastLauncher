package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun ThemeSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingTheme by rememberSaveable { mutableStateOf(false) }
    val appearance = state.appearance
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.Theme) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_theme_title),
                    value = stringResource(appearance.theme.label()),
                    onClick = { choosingTheme = true },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.PitchBlack) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_pitch_black_title),
                    summary = stringResource(R.string.settings_pitch_black_summary),
                    checked = appearance.pitchBlack,
                    onCheckedChange = { onEvent(SettingsEvent.PitchBlackChanged(it)) },
                    enabled = enabled && appearance.theme != ThemeMode.Light,
                )
            }
            setting(SearchableSetting.WallpaperDim) {
                SettingsSliderRow(
                    title = stringResource(R.string.settings_wallpaper_dim_title),
                    value = appearance.homeDimPercent,
                    valueRange = 0..AppearanceSettings.MAX_HOME_DIM_PERCENT,
                    step = AppearanceSettings.HOME_DIM_STEP_PERCENT,
                    valueLabel = { stringResource(R.string.settings_wallpaper_dim_value, it) },
                    onValueChangeFinished = { onEvent(SettingsEvent.WallpaperDimChanged(it)) },
                    enabled = enabled,
                )
            }
        }
    }
    if (choosingTheme) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_theme_title),
            choices = ThemeMode.entries.map { SettingsChoice(it, stringResource(it.label())) },
            selected = appearance.theme,
            onSelect = {
                choosingTheme = false
                onEvent(SettingsEvent.ThemeSelected(it))
            },
            onDismiss = { choosingTheme = false },
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun ThemeSettingsPagePreview() {
    DastLauncherTheme { ThemeSettingsPage(state = SettingsPreviewData.theme, onEvent = {}) }
}
