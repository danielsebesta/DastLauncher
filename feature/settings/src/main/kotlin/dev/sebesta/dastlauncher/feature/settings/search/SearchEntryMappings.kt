package dev.sebesta.dastlauncher.feature.settings.search

import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.feature.settings.ui.rowSwipeRight

internal fun ConfigurableGesture.searchEntry(railSide: ThumbSide): SearchableSetting = when (this) {
    ConfigurableGesture.SwipeUp -> SearchableSetting.SwipeUp
    ConfigurableGesture.SwipeDown -> SearchableSetting.SwipeDown
    ConfigurableGesture.DoubleTap -> SearchableSetting.DoubleTap
    ConfigurableGesture.LongPress -> SearchableSetting.LongPress
    ConfigurableGesture.HomeWhileHome -> SearchableSetting.HomeWhileHome
    rowSwipeRight(railSide) -> SearchableSetting.RowSwipeRight
    else -> SearchableSetting.RowSwipeLeft
}

internal fun IconSourcePreset.searchEntry(): SearchableSetting = when (this) {
    IconSourcePreset.MaterialYou -> SearchableSetting.IconsMaterialYou
    IconSourcePreset.Original -> SearchableSetting.IconsOriginal
}
