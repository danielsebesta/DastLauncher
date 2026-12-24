package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.max

internal fun rowSwipeClaimed(dx: Float, config: ArbiterConfig): Boolean =
    if (dx * config.thumbSide.edgeSign > 0f) config.rowSwipeTowardThumb else config.rowSwipeTowardOther

internal fun ArbiterState.RowSwipe.pullAt(x: Float, config: ArbiterConfig): Float {
    val sign = if (towardThumb) config.thumbSide.edgeSign else -config.thumbSide.edgeSign
    return max(0f, (x - downX) * sign - config.slop)
}

internal fun ArbiterState.RowSwipe.isArmedAt(pull: Float, config: ArbiterConfig): Boolean {
    if (!opensPopup) return pull >= config.swipeArmDistance
    val distance = (config.popupDistance - config.slop).coerceAtLeast(0f)
    return pull >= if (armed) distance * ArbiterConfig.POPUP_FOLD_SHARE else distance
}
