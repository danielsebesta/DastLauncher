package dev.sebesta.dastlauncher.core.ui.swipe

import kotlin.math.abs
import kotlin.math.max

object RowSwipeRule {
    const val ARM_DISTANCE_DP = 72
    const val POPUP_DISTANCE_DP = 32
    const val POPUP_FOLD_SHARE = 0.7f
    const val HORIZONTAL_BIAS = 1.5f

    fun isSideways(dx: Float, dy: Float, bias: Float = HORIZONTAL_BIAS): Boolean = abs(dx) > bias * abs(dy)

    fun pull(travel: Float, slop: Float): Float = max(0f, travel - slop)

    fun popupArmed(pull: Float, wasArmed: Boolean, popupDistance: Float, slop: Float): Boolean {
        val distance = (popupDistance - slop).coerceAtLeast(0f)
        return pull >= if (wasArmed) distance * POPUP_FOLD_SHARE else distance
    }

    fun armed(pull: Float, armDistance: Float): Boolean = pull >= armDistance
}
