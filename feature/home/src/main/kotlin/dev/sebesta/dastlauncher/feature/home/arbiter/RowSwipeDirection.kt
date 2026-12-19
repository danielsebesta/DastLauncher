package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.max

internal fun rowSwipeClaimed(dx: Float, config: ArbiterConfig): Boolean =
    if (dx * config.thumbSide.edgeSign > 0f) config.rowSwipeTowardThumb else config.rowSwipeTowardOther

internal fun ArbiterState.RowSwipe.pullAt(x: Float, config: ArbiterConfig): Float {
    val sign = if (towardThumb) config.thumbSide.edgeSign else -config.thumbSide.edgeSign
    return max(0f, (x - downX) * sign - config.slop)
}
