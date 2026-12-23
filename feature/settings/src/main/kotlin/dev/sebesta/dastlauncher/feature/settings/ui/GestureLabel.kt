package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.R

@StringRes
internal fun ConfigurableGesture.label(railSide: ThumbSide): Int = when (this) {
    ConfigurableGesture.SwipeUp -> R.string.settings_gesture_swipe_up

    ConfigurableGesture.SwipeDown -> R.string.settings_gesture_swipe_down

    ConfigurableGesture.DoubleTap -> R.string.settings_gesture_double_tap

    ConfigurableGesture.LongPress -> R.string.settings_gesture_long_press

    ConfigurableGesture.RowSwipeTowardThumb, ConfigurableGesture.RowSwipeTowardOther ->
        if (this == rowSwipeRight(railSide)) {
            R.string.settings_gesture_row_swipe_right
        } else {
            R.string.settings_gesture_row_swipe_left
        }

    ConfigurableGesture.HomeWhileHome -> R.string.settings_gesture_home_while_home
}

internal fun rowSwipeRight(railSide: ThumbSide): ConfigurableGesture =
    if (railSide ==
        ThumbSide.Right
    ) {
        ConfigurableGesture.RowSwipeTowardThumb
    } else {
        ConfigurableGesture.RowSwipeTowardOther
    }

internal fun rowSwipeLeft(railSide: ThumbSide): ConfigurableGesture =
    if (railSide ==
        ThumbSide.Right
    ) {
        ConfigurableGesture.RowSwipeTowardOther
    } else {
        ConfigurableGesture.RowSwipeTowardThumb
    }
