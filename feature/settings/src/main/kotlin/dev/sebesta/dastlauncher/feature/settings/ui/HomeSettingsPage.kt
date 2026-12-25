package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.HomeRotation
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun HomeSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingRotation by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.HomeScreenApp) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_home_app_title),
                    summary = stringResource(homeAppStatus(state.isHomeApp)),
                    onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.FavouriteNames) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_favourite_labels_title),
                    checked = state.home.showFavouriteLabels,
                    onCheckedChange = { onEvent(SettingsEvent.ShowFavouriteLabelsChanged(it)) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.Suggestions) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_suggestions_title),
                    checked = state.home.showSuggestions,
                    onCheckedChange = { onEvent(SettingsEvent.ShowSuggestionsChanged(it)) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.HideStatusBar) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_hide_status_bar_title),
                    checked = state.home.hideStatusBar,
                    onCheckedChange = { onEvent(SettingsEvent.HideStatusBarChanged(it)) },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.HomeRotation) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_rotation_title),
                    value = stringResource(state.home.rotation.label()),
                    onClick = { choosingRotation = true },
                    enabled = enabled,
                )
            }
        }
        HiddenAppsGroup(count = state.hiddenAppCount, enabled = enabled, onEvent = onEvent)
    }
    if (choosingRotation) {
        RotationDialog(state.home.rotation, onEvent, onClose = { choosingRotation = false })
    }
}

@Composable
private fun RotationDialog(selected: HomeRotation, onEvent: (SettingsEvent) -> Unit, onClose: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_rotation_title),
        choices = HomeRotation.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = { rotation ->
            onClose()
            onEvent(SettingsEvent.HomeRotationSelected(rotation))
        },
        onDismiss = onClose,
    )
}

@Composable
private fun HiddenAppsGroup(count: Int, enabled: Boolean, onEvent: (SettingsEvent) -> Unit) {
    SettingsCardGroup {
        setting(SearchableSetting.HiddenApps) {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_hidden_apps_title),
                summary = hiddenAppsSummary(count),
                onClick = { onEvent(SettingsEvent.PageOpened(SettingsPage.HiddenApps)) },
                enabled = enabled,
            )
        }
    }
}

@Composable
private fun hiddenAppsSummary(count: Int): String = if (count == 0) {
    stringResource(R.string.settings_hidden_apps_none)
} else {
    pluralStringResource(R.plurals.settings_hidden_apps_count, count, count)
}

@StringRes
internal fun homeAppStatus(isHomeApp: Boolean): Int =
    if (isHomeApp) R.string.onboarding_welcome_name else R.string.settings_home_app_is_not_home

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPagePreview() {
    DastLauncherTheme { HomeSettingsPage(state = SettingsPreviewData.home, onEvent = {}) }
}
