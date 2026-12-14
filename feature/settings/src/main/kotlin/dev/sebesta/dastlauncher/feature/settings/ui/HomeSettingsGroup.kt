package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/** The Home section's switch and value rows inside one [SegmentedCardGroup]. */
@Composable
internal fun HomeSettingsGroup(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
    onChooseThumbSide: () -> Unit,
) {
    SegmentedCardGroup {
        homePrimaryRows(state, onEvent, enabled, onChooseThumbSide)
        homeSwitchRows(state, onEvent, enabled)
    }
}

private fun SegmentedCardGroupScope.homePrimaryRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
    onChooseThumbSide: () -> Unit,
) {
    item {
        SettingsNavigationRow(
            title = stringResource(R.string.settings_home_app_title),
            summary = stringResource(
                if (state.isHomeApp) R.string.settings_home_app_is_home else R.string.settings_home_app_is_not_home,
            ),
            onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
            enabled = enabled,
        )
    }
    item {
        SettingsValueRow(
            title = stringResource(R.string.settings_thumb_side_title),
            value = stringResource(state.home.thumbSide.label()),
            onClick = onChooseThumbSide,
            enabled = enabled,
        )
    }
}

private fun SegmentedCardGroupScope.homeSwitchRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
) {
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_favourite_labels_title),
            summary = stringResource(R.string.settings_favourite_labels_summary),
            checked = state.home.showFavouriteLabels,
            onCheckedChange = { onEvent(SettingsEvent.ShowFavouriteLabelsChanged(it)) },
            enabled = enabled,
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_title),
            summary = stringResource(R.string.settings_rail_summary),
            checked = state.home.showRail,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailChanged(it)) },
            enabled = enabled,
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_tick_title),
            summary = stringResource(R.string.settings_tick_summary),
            checked = state.home.tickPerLetter,
            onCheckedChange = { onEvent(SettingsEvent.TickPerLetterChanged(it)) },
            enabled = enabled && state.home.showRail,
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_suggestions_title),
            summary = stringResource(R.string.settings_suggestions_summary),
            checked = state.home.showSuggestions,
            onCheckedChange = { onEvent(SettingsEvent.ShowSuggestionsChanged(it)) },
            enabled = enabled,
        )
    }
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_sort_by_usage_title),
            summary = stringResource(R.string.settings_sort_by_usage_summary),
            checked = state.home.sortWithinSectionByUsage,
            onCheckedChange = { onEvent(SettingsEvent.SortWithinSectionByUsageChanged(it)) },
            enabled = enabled,
        )
    }
}
