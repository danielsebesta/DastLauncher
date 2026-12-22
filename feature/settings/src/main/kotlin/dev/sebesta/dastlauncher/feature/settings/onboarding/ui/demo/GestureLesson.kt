package dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class GestureLesson(@param:StringRes val title: Int, @param:StringRes val text: Int, val still: Float) {
    Tap(R.string.wizard_gesture_tap, R.string.wizard_gesture_tap_text, still = 0.28f),
    Swipe(R.string.wizard_gesture_swipe, R.string.wizard_gesture_swipe_text, still = 0.62f),
    Hold(R.string.wizard_gesture_hold, R.string.wizard_gesture_hold_text, still = 0.75f),
    Reorder(R.string.wizard_gesture_reorder, R.string.wizard_gesture_reorder_text, still = 0.5f),
    ;

    val next: GestureLesson get() = entries[(ordinal + 1) % entries.size]
}
