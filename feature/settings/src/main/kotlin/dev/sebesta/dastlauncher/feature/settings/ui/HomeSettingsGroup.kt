package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.glance.R as GlanceR

@Composable
internal fun HomeSettingsGroup(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
    onChooseThumbSide: () -> Unit,
    clockStyle: GlanceClockStyle,
    onChooseClockStyle: () -> Unit,
    clockTapAction: GlanceTapAction,
    onChooseClockTap: () -> Unit,
    dateTapAction: GlanceTapAction,
    onChooseDateTap: () -> Unit,
    onChooseRotation: () -> Unit,
) {
    SettingsCardGroup {
        homePrimaryRows(
            state,
            onEvent,
            enabled,
            onChooseThumbSide,
            clockStyle,
            onChooseClockStyle,
            clockTapAction,
            onChooseClockTap,
            dateTapAction,
            onChooseDateTap,
            onChooseRotation,
        )
        homeSwitchRows(state, onEvent, enabled)
        homeScreenSwitchRows(state, onEvent, enabled)
    }
}

private fun SettingsCardGroupScope.homePrimaryRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
    onChooseThumbSide: () -> Unit,
    clockStyle: GlanceClockStyle,
    onChooseClockStyle: () -> Unit,
    clockTapAction: GlanceTapAction,
    onChooseClockTap: () -> Unit,
    dateTapAction: GlanceTapAction,
    onChooseDateTap: () -> Unit,
    onChooseRotation: () -> Unit,
) {
    setting(SearchableSetting.HomeScreenApp) {
        SettingsNavigationRow(
            title = stringResource(R.string.settings_home_app_title),
            summary = stringResource(
                if (state.isHomeApp) R.string.settings_home_app_is_home else R.string.settings_home_app_is_not_home,
            ),
            onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.SetupGuide) {
        SettingsNavigationRow(
            title = stringResource(R.string.settings_guide_title),
            summary = stringResource(R.string.settings_guide_summary),
            onClick = { onEvent(SettingsEvent.GuideRequested) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.ThumbSide) {
        SettingsValueRow(
            title = stringResource(R.string.settings_thumb_side_title),
            value = stringResource(state.home.thumbSide.label()),
            onClick = onChooseThumbSide,
            enabled = enabled,
        )
    }
    setting(SearchableSetting.GlanceClockStyle) {
        SettingsValueRow(
            title = stringResource(R.string.settings_clock_style_title),
            value = stringResource(clockStyle.labelRes()),
            onClick = onChooseClockStyle,
            enabled = enabled,
        )
    }
    setting(SearchableSetting.ClockTap) {
        SettingsValueRow(
            title = stringResource(R.string.settings_clock_tap_title),
            value = clockTapAction.label(state.gestureAppOptions),
            onClick = onChooseClockTap,
            enabled = enabled,
        )
    }
    setting(SearchableSetting.DateTap) {
        SettingsValueRow(
            title = stringResource(R.string.settings_date_tap_title),
            value = dateTapAction.label(state.gestureAppOptions),
            onClick = onChooseDateTap,
            enabled = enabled,
        )
    }
    setting(SearchableSetting.HomeRotation) {
        SettingsValueRow(
            title = stringResource(R.string.settings_rotation_title),
            value = stringResource(state.home.rotation.label()),
            onClick = onChooseRotation,
            enabled = enabled,
        )
    }
}

private fun SettingsCardGroupScope.stepsRow(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
) {
    if (state.steps.available) {
        setting(SearchableSetting.Steps) {
            SettingsSwitchRow(
                title = stringResource(GlanceR.string.glance_menu_steps),
                summary = stringResource(GlanceR.string.glance_menu_steps_summary),
                checked = state.steps.on,
                onCheckedChange = { onEvent(SettingsEvent.StepsChanged(it)) },
                enabled = enabled,
            )
        }
    }
}

private fun SettingsCardGroupScope.homeSwitchRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
) {
    setting(SearchableSetting.FavouriteNames) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_favourite_labels_title),
            summary = stringResource(R.string.settings_favourite_labels_summary),
            checked = state.home.showFavouriteLabels,
            onCheckedChange = { onEvent(SettingsEvent.ShowFavouriteLabelsChanged(it)) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.ShowRail) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_title),
            summary = stringResource(R.string.settings_rail_summary),
            checked = state.home.showRail,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailChanged(it)) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.BluetoothDevice) {
        SettingsNavigationRow(
            title = stringResource(GlanceR.string.glance_menu_bluetooth),
            summary = stringResource(GlanceR.string.glance_menu_bluetooth_summary),
            onClick = { onEvent(SettingsEvent.BluetoothDeviceRequested) },
            enabled = enabled,
        )
    }
    stepsRow(state, onEvent, enabled)
    setting(SearchableSetting.TickPerLetter) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_tick_title),
            summary = stringResource(R.string.settings_tick_summary),
            checked = state.home.tickPerLetter,
            onCheckedChange = { onEvent(SettingsEvent.TickPerLetterChanged(it)) },
            enabled = enabled && state.home.showRail,
        )
    }
    setting(SearchableSetting.Suggestions) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_suggestions_title),
            summary = stringResource(R.string.settings_suggestions_summary),
            checked = state.home.showSuggestions,
            onCheckedChange = { onEvent(SettingsEvent.ShowSuggestionsChanged(it)) },
            enabled = enabled,
        )
    }
    setting(SearchableSetting.SortByUsage) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_sort_by_usage_title),
            summary = stringResource(R.string.settings_sort_by_usage_summary),
            checked = state.home.sortWithinSectionByUsage,
            onCheckedChange = { onEvent(SettingsEvent.SortWithinSectionByUsageChanged(it)) },
            enabled = enabled,
        )
    }
}

private fun SettingsCardGroupScope.homeScreenSwitchRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
) {
    setting(SearchableSetting.HideStatusBar) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_hide_status_bar_title),
            summary = stringResource(R.string.settings_hide_status_bar_summary),
            checked = state.home.hideStatusBar,
            onCheckedChange = { onEvent(SettingsEvent.HideStatusBarChanged(it)) },
            enabled = enabled,
        )
    }
}
