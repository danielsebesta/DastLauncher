package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AccentSource as Accent

/**
 * The row to point at for this entry. Some rows exist only while another choice is made; until then it is the row
 * where that choice is made.
 */
internal fun SearchableSetting.rowShownIn(state: SettingsUiState): SearchableSetting = when (this) {
    SearchableSetting.PresetAccent ->
        if (state.appearance.accent is Accent.Preset) this else SearchableSetting.AccentSource

    SearchableSetting.CustomAccent ->
        if (state.appearance.accent is Accent.Custom) this else SearchableSetting.AccentSource

    // The times exist only while the schedule is on; until then the switch is where they are turned on.
    SearchableSetting.NotificationSummaryTimes ->
        if (state.summarySchedule.enabled) this else SearchableSetting.NotificationSummary

    SearchableSetting.UnknownAppOwnIcon,
    SearchableSetting.UnknownAppMonogram,
    SearchableSetting.UnknownAppRing,
    -> if (state.usesMaterialSymbols()) this else SearchableSetting.IconsMaterialSymbols

    // The hide switch is Android 15's own setting; on Android 16+ the Private space row is what remains.
    SearchableSetting.PrivateSpaceHideWhenLocked ->
        if (state.privateSpaceHideSwitchShown) this else SearchableSetting.PrivateSpace

    else -> this
}

private fun SettingsUiState.usesMaterialSymbols(): Boolean = selectedIconSourcePreset(
    selectedIconPacks,
    appearance.themedIcons,
    appearance.materialSymbolsDefault,
) == IconSourcePreset.MaterialSymbols
