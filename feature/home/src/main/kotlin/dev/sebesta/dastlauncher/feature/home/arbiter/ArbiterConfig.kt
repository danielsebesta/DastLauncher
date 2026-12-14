package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * Distances are in pixels. The defaults are the numbers of home and rail spec rules 41 and 42: a move is horizontal
 * when its horizontal part exceeds [horizontalBias] times its vertical part, and a row swipe is armed once it is pulled
 * [swipeArmDistance] (72 dp, [DEFAULT_ARM_DISTANCE_DP]). A row claims a sideways swipe toward the thumb edge only while
 * [rowSwipeTowardThumb] is true and one toward the other edge only while [rowSwipeTowardOther] is true: each is false
 * when that direction's binding is Nothing, and the touch then falls to the home surface (gestures spec rule 8).
 *
 * [atRest] says home is at rest: the list is closed and the column is at its start. Only then does an upward swipe
 * belong to home and end in a request to open search (gestures spec rules 5 and 6, design brief section 4): it is
 * vertical when it rises more than [verticalBias] times its sideways travel and counts once it has risen
 * [swipeArmDistance]. It starts anywhere when [searchFromColumn] is true, which is while the favourites fit on the
 * screen; otherwise only in the header zone, so favourites that overflow still scroll. Also only at rest is a
 * downward movement in the column left to the gestures spec, because there is nothing to scroll. A long-press on
 * empty space asks for the widget picker, also only at rest.
 */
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
) {
    companion object {
        const val DEFAULT_HORIZONTAL_BIAS = 1.5f
        const val DEFAULT_ARM_DISTANCE_DP = 72
        const val DEFAULT_VERTICAL_BIAS = 2f
    }
}
