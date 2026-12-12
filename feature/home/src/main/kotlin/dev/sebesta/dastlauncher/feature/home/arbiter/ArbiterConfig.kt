package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * Distances are in pixels. The defaults are the numbers of home and rail spec rules 41 and 42: a move is horizontal
 * when its horizontal part exceeds [horizontalBias] times its vertical part, and a row swipe toward the thumb edge is
 * armed once it is pulled [swipeArmDistance] (72 dp, [DEFAULT_ARM_DISTANCE_DP]).
 *
 * [atRest] says the column is scrolled to its start. Only then does an upward swipe that starts on empty space in the
 * header zone belong to home and end in a request to open search (gestures spec rules 5 and 6): it is vertical when it
 * rises more than [verticalBias] times its sideways travel and counts once it has risen [swipeArmDistance]. Also only
 * then is a downward movement in the column left to the gestures spec, because there is nothing to scroll.
 */
internal data class ArbiterConfig(
    val slop: Float,
    val swipeArmDistance: Float,
    val thumbSide: ThumbSide,
    val horizontalBias: Float = DEFAULT_HORIZONTAL_BIAS,
    val atRest: Boolean = false,
    val verticalBias: Float = DEFAULT_VERTICAL_BIAS,
) {
    companion object {
        const val DEFAULT_HORIZONTAL_BIAS = 1.5f
        const val DEFAULT_ARM_DISTANCE_DP = 72
        const val DEFAULT_VERTICAL_BIAS = 2f
    }
}
