package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

internal fun SearchableSetting.rowShownIn(state: SettingsUiState): SearchableSetting = when (this) {
    SearchableSetting.NotificationSummaryTimes ->
        if (state.summarySchedule.enabled) this else SearchableSetting.NotificationSummary

    SearchableSetting.PrivateSpaceHideWhenLocked ->
        if (state.privateSpaceHideSwitchShown) this else SearchableSetting.PrivateSpace

    SearchableSetting.IconCoverage ->
        if (state.selectedIconPacks.isNotEmpty()) this else SearchableSetting.IconPacks.rowShownIn(state)

    SearchableSetting.IconPacks ->
        if (state.installedIconPacks.isNotEmpty()) this else SearchableSetting.IconsMaterialYou

    else -> this
}
