package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule

internal fun rowSwipeClaimed(dx: Float, config: ArbiterConfig): Boolean =
    if (dx * config.thumbSide.edgeSign > 0f) config.rowSwipeTowardThumb else config.rowSwipeTowardOther

internal fun ArbiterState.RowSwipe.pullAt(x: Float, config: ArbiterConfig): Float {
    val sign = if (towardThumb) config.thumbSide.edgeSign else -config.thumbSide.edgeSign
    return RowSwipeRule.pull((x - downX) * sign, config.slop)
}

internal fun ArbiterState.RowSwipe.isArmedAt(pull: Float, config: ArbiterConfig): Boolean =
    if (opensPopup) {
        RowSwipeRule.popupArmed(pull, armed, config.popupDistance, config.slop)
    } else {
        RowSwipeRule.armed(pull, config.swipeArmDistance)
    }
