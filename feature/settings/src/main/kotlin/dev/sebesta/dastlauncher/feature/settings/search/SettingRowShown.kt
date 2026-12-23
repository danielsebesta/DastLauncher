package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

internal fun SearchableSetting.rowShownIn(state: SettingsUiState): SearchableSetting = when (this) {
    SearchableSetting.NotificationSummaryTimes ->
        if (state.summarySchedule.enabled) this else SearchableSetting.NotificationSummary

    SearchableSetting.PrivateSpaceHideWhenLocked ->
        if (state.privateSpaceHideSwitchShown) this else SearchableSetting.PrivateSpace

    else -> this
}
