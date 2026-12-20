package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset

internal fun SearchableSetting.rowShownIn(state: SettingsUiState): SearchableSetting = when (this) {
    SearchableSetting.NotificationSummaryTimes ->
        if (state.summarySchedule.enabled) this else SearchableSetting.NotificationSummary

    SearchableSetting.UnknownAppOwnIcon,
    SearchableSetting.UnknownAppMonogram,
    SearchableSetting.UnknownAppRing,
    -> if (state.usesMaterialSymbols()) this else SearchableSetting.IconsMaterialSymbols

    SearchableSetting.PrivateSpaceHideWhenLocked ->
        if (state.privateSpaceHideSwitchShown) this else SearchableSetting.PrivateSpace

    else -> this
}

private fun SettingsUiState.usesMaterialSymbols(): Boolean = selectedIconSourcePreset(
    selectedIconPacks,
    appearance.themedIcons,
    appearance.materialSymbolsDefault,
) == IconSourcePreset.MaterialSymbols
