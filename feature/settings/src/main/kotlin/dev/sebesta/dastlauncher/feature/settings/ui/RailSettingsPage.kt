package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.RailSize
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun RailSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingThumbSide by rememberSaveable { mutableStateOf(false) }
    var choosingSize by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            railVisibility(state, onEvent)
            setting(SearchableSetting.ThumbSide) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_thumb_side_title),
                    value = stringResource(state.home.thumbSide.label()),
                    onClick = { choosingThumbSide = true },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.RailSize) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_rail_size_title),
                    value = stringResource(state.home.railSize.label()),
                    onClick = { choosingSize = true },
                    enabled = enabled && state.home.showRail,
                )
            }
            setting(SearchableSetting.RailFollowsFinger) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_rail_follows_title),
                    summary = stringResource(R.string.settings_rail_follows_summary),
                    checked = state.home.railFollowsFinger,
                    onCheckedChange = { onEvent(SettingsEvent.RailFollowsFingerChanged(it)) },
                    enabled = enabled && state.home.showRail,
                )
            }
            setting(SearchableSetting.TickPerLetter) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_tick_title),
                    checked = state.home.tickPerLetter,
                    onCheckedChange = { onEvent(SettingsEvent.TickPerLetterChanged(it)) },
                    enabled = enabled && state.home.showRail,
                )
            }
            setting(SearchableSetting.SortByUsage) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_sort_by_usage_title),
                    checked = state.home.sortWithinSectionByUsage,
                    onCheckedChange = { onEvent(SettingsEvent.SortWithinSectionByUsageChanged(it)) },
                    enabled = enabled,
                )
            }
        }
    }
    if (choosingThumbSide) {
        ThumbSideDialog(state.home.thumbSide, onEvent) { choosingThumbSide = false }
    }
    if (choosingSize) RailSizeDialog(state.home.railSize, onEvent) { choosingSize = false }
}

private fun SettingsCardGroupScope.railVisibility(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    val enabled = !state.isLoading
    setting(SearchableSetting.ShowRail) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_title),
            checked = state.home.showRail,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailChanged(it)) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.RailLettersOnHome) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_letters_on_home_title),
            summary = stringResource(R.string.settings_rail_letters_on_home_summary),
            checked = state.home.showRailLettersOnHome,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailLettersOnHomeChanged(it)) },
            enabled = enabled && state.home.showRail,
        )
    }
}

@Composable
private fun ThumbSideDialog(selected: ThumbSide, onEvent: (SettingsEvent) -> Unit, onClose: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_thumb_side_title),
        choices = ThumbSide.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = { side ->
            onClose()
            onEvent(SettingsEvent.ThumbSideSelected(side))
        },
        onDismiss = onClose,
    )
}

@Composable
private fun RailSizeDialog(selected: RailSize, onEvent: (SettingsEvent) -> Unit, onClose: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_rail_size_title),
        choices = RailSize.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = { size ->
            onClose()
            onEvent(SettingsEvent.RailSizeSelected(size))
        },
        onDismiss = onClose,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RailSettingsPagePreview() {
    DastLauncherTheme { RailSettingsPage(state = SettingsPreviewData.rail, onEvent = {}) }
}
