package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.feature.settings.R

/** What each binding row is called (gestures spec rule 27): the gesture in words, on home or on a row. */
@StringRes
internal fun ConfigurableGesture.label(): Int = when (this) {
    ConfigurableGesture.SwipeUp -> R.string.settings_gesture_swipe_up
    ConfigurableGesture.SwipeDown -> R.string.settings_gesture_swipe_down
    ConfigurableGesture.DoubleTap -> R.string.settings_gesture_double_tap
    ConfigurableGesture.LongPress -> R.string.settings_gesture_long_press
    ConfigurableGesture.RowSwipeTowardThumb -> R.string.settings_gesture_row_swipe_toward_thumb
    ConfigurableGesture.RowSwipeTowardOther -> R.string.settings_gesture_row_swipe_toward_other
    ConfigurableGesture.HomeWhileHome -> R.string.settings_gesture_home_while_home
}
