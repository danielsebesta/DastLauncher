package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset

/** Which index entry a row is, for the rows that pages build from a list. */
internal fun ConfigurableGesture.searchEntry(): SearchableSetting = when (this) {
    ConfigurableGesture.SwipeUp -> SearchableSetting.SwipeUp
    ConfigurableGesture.SwipeDown -> SearchableSetting.SwipeDown
    ConfigurableGesture.DoubleTap -> SearchableSetting.DoubleTap
    ConfigurableGesture.LongPress -> SearchableSetting.LongPress
    ConfigurableGesture.HomeWhileHome -> SearchableSetting.HomeWhileHome
    ConfigurableGesture.RowSwipeTowardThumb -> SearchableSetting.RowSwipeTowardThumb
    ConfigurableGesture.RowSwipeTowardOther -> SearchableSetting.RowSwipeTowardOther
}

internal fun IconSourcePreset.searchEntry(): SearchableSetting = when (this) {
    IconSourcePreset.System -> SearchableSetting.IconsSystem
    IconSourcePreset.MaterialYou -> SearchableSetting.IconsMaterialYou
    IconSourcePreset.MaterialSymbols -> SearchableSetting.IconsMaterialSymbols
}
