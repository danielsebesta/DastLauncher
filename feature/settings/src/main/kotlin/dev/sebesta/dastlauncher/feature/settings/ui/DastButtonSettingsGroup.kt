package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun DastButtonSettingsGroup(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
    onChoose: (DastButtonSlot) -> Unit,
) {
    val button = state.home.dastButton
    SettingsGroup(stringResource(R.string.settings_dast_button_group)) {
        SettingsCardGroup {
            setting(SearchableSetting.DastButton) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_dast_button_title),
                    summary = stringResource(R.string.settings_dast_button_summary),
                    checked = button.enabled,
                    onCheckedChange = { onEvent(SettingsEvent.DastButtonChanged(button.copy(enabled = it))) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.DastButtonLogo) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_dast_button_logo_title),
                    summary = stringResource(R.string.settings_dast_button_logo_summary),
                    checked = button.useLogo,
                    onCheckedChange = { onEvent(SettingsEvent.DastButtonChanged(button.copy(useLogo = it))) },
                    enabled = enabled && button.enabled,
                )
            }
            setting(SearchableSetting.DastButtonTap) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_dast_button_tap_title),
                    value = button.tap.label(state.gestureAppOptions),
                    onClick = { onChoose(DastButtonSlot.Tap) },
                    enabled = enabled && button.enabled,
                )
            }
            setting(SearchableSetting.DastButtonSwipeUp) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_dast_button_swipe_title),
                    value = button.swipeUp.label(state.gestureAppOptions),
                    onClick = { onChoose(DastButtonSlot.SwipeUp) },
                    enabled = enabled && button.enabled,
                )
            }
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun DastButtonSettingsGroupPreview() {
    DastLauncherTheme {
        SettingsPageColumn {
            DastButtonSettingsGroup(
                state = SettingsUiState(isLoading = false),
                onEvent = {},
                enabled = true,
                onChoose = {},
            )
        }
    }
}
