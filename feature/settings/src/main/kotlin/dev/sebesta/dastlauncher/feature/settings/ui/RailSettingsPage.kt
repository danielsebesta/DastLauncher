package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.RailLook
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
    var look by remember(state.home.railLook) { mutableStateOf(state.home.railLook) }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        RailPreviewCard(
            letters = state.railLetters,
            thumbSide = state.home.thumbSide,
            look = look,
            shown = state.home.showRail,
        )
        SettingsCardGroup {
            showRail(state, onEvent)
            railLook(state.home.railLook, enabled && state.home.showRail, onPreview = { look = it }) {
                onEvent(SettingsEvent.RailLookChanged(it))
            }
        }
        SettingsCardGroup {
            railLettersOnHome(state, onEvent)
            setting(SearchableSetting.ThumbSide) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_thumb_side_title),
                    value = stringResource(state.home.thumbSide.label()),
                    onClick = { choosingThumbSide = true },
                    enabled = enabled,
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
}

private fun SettingsCardGroupScope.railLook(
    look: RailLook,
    enabled: Boolean,
    onPreview: (RailLook) -> Unit,
    onChange: (RailLook) -> Unit,
) {
    setting(SearchableSetting.RailLetterSize) {
        SettingsSliderRow(
            title = stringResource(R.string.settings_rail_letter_size_title),
            value = look.letterSp,
            valueRange = RailLook.LetterRange,
            step = RailLook.LETTER_STEP_SP,
            valueLabel = { stringResource(R.string.settings_rail_letter_size_value, it) },
            onValueChangeFinished = { onChange(look.copy(letterSp = it)) },
            enabled = enabled,
            onValueChange = { onPreview(look.copy(letterSp = it)) },
        )
    }
    setting(SearchableSetting.RailSpacing) {
        SettingsSliderRow(
            title = stringResource(R.string.settings_rail_spacing_title),
            value = look.spacingPercent,
            valueRange = RailLook.SpacingRange,
            step = RailLook.SPACING_STEP_PERCENT,
            valueLabel = { stringResource(R.string.settings_wallpaper_dim_value, it) },
            onValueChangeFinished = { onChange(look.copy(spacingPercent = it)) },
            enabled = enabled,
            onValueChange = { onPreview(look.copy(spacingPercent = it)) },
        )
    }
}

private fun SettingsCardGroupScope.showRail(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    setting(SearchableSetting.ShowRail) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_title),
            checked = state.home.showRail,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailChanged(it)) },
            enabled = !state.isLoading,
        )
    }
}

private fun SettingsCardGroupScope.railLettersOnHome(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    val enabled = !state.isLoading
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

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RailSettingsPagePreview() {
    DastLauncherTheme { RailSettingsPage(state = SettingsPreviewData.rail, onEvent = {}) }
}
