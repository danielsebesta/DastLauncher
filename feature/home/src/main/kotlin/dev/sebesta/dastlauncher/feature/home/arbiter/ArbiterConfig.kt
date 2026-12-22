package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal data class ArbiterConfig(
    val slop: Float,
    val swipeArmDistance: Float,
    val thumbSide: ThumbSide,
    val horizontalBias: Float = DEFAULT_HORIZONTAL_BIAS,
    val atRest: Boolean = false,
    val verticalBias: Float = DEFAULT_VERTICAL_BIAS,
    val searchFromColumn: Boolean = true,
    val emptySpaceDoubleTapEnabled: Boolean = false,
    val rowSwipeTowardThumb: Boolean = true,
    val rowSwipeTowardOther: Boolean = true,
    val listClosed: Boolean = false,
) {
    fun swipeUpOpensSearch(target: TouchTarget): Boolean = when (target) {
        TouchTarget.Widget, TouchTarget.Card, TouchTarget.Rail, TouchTarget.ActionButton, TouchTarget.Editor -> false
        else -> if (atRest) searchFromColumn else listClosed && searchFromColumn
    }

    companion object {
        const val DEFAULT_HORIZONTAL_BIAS = 1.5f
        const val DEFAULT_ARM_DISTANCE_DP = 72
        const val DEFAULT_VERTICAL_BIAS = 2f
    }
}
