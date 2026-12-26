package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule

internal data class ArbiterConfig(
    val slop: Float,
    val swipeArmDistance: Float,
    val thumbSide: ThumbSide,
    val horizontalBias: Float = DEFAULT_HORIZONTAL_BIAS,
    val atRest: Boolean = false,
    val verticalBias: Float = DEFAULT_VERTICAL_BIAS,
    val searchFromColumn: Boolean = true,
    val rowSwipeTowardThumb: Boolean = true,
    val rowSwipeTowardOther: Boolean = true,
    val popupTowardThumb: Boolean = false,
    val popupTowardOther: Boolean = false,
    val popupDistance: Float = swipeArmDistance,
    val listClosed: Boolean = false,
    val flingDistance: Float = swipeArmDistance,
    val flingVelocity: Float = Float.POSITIVE_INFINITY,
) {
    fun opensPopup(target: TouchTarget.Row, towardThumb: Boolean): Boolean =
        target.hasPopup && if (towardThumb) popupTowardThumb else popupTowardOther

    fun swipeUpOpensSearch(target: TouchTarget): Boolean = when (target) {
        TouchTarget.Widget, TouchTarget.Card, TouchTarget.Rail, TouchTarget.RailAtBackEdge,
        TouchTarget.ActionButton, TouchTarget.Editor,
        -> false

        else -> if (atRest) searchFromColumn else listClosed && searchFromColumn
    }

    companion object {
        const val DEFAULT_HORIZONTAL_BIAS = RowSwipeRule.HORIZONTAL_BIAS
        const val DEFAULT_ARM_DISTANCE_DP = RowSwipeRule.ARM_DISTANCE_DP
        const val DEFAULT_POPUP_DISTANCE_DP = RowSwipeRule.POPUP_DISTANCE_DP
        const val DEFAULT_FLING_DISTANCE_DP = 40
        const val DEFAULT_FLING_VELOCITY_DP = 1000
        const val DEFAULT_VERTICAL_BIAS = 2f
    }
}
