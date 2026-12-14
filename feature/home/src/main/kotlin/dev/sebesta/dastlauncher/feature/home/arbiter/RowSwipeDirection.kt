package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.max

/**
 * A row takes a sideways swipe only in a direction whose binding does something; the thumb edge is physical, so
 * neither the layout direction nor the language flips it (gestures spec rule 8).
 */
internal fun rowSwipeClaimed(dx: Float, config: ArbiterConfig): Boolean =
    if (dx * config.thumbSide.edgeSign > 0f) config.rowSwipeTowardThumb else config.rowSwipeTowardOther

/**
 * How far the row is pulled toward the edge its swipe started for, after the slop, so the row does not jump when the
 * swipe begins. Movement back past where the finger came down pulls it nowhere.
 */
internal fun ArbiterState.RowSwipe.pullAt(x: Float, config: ArbiterConfig): Float {
    val sign = if (towardThumb) config.thumbSide.edgeSign else -config.thumbSide.edgeSign
    return max(0f, (x - downX) * sign - config.slop)
}
