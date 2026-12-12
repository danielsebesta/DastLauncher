package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

/** Whether a move from the touch-down point is the upward swipe of the gestures spec (rule 5). */
internal fun isUpwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy < 0f && abs(dy) > config.verticalBias * abs(dx)

/** Moves the swipe to [rise] pixels above where the finger came down; arming it once it has risen far enough. */
internal fun ArbiterState.EmptySpaceSwipe.rise(rise: Float, config: ArbiterConfig): ArbiterTransition {
    val nowArmed = rise >= config.swipeArmDistance
    val effects = if (nowArmed && !armed) listOf(ArbiterEffect.EmptySpaceSwipeUpArmed) else emptyList()
    return ArbiterTransition(copy(armed = nowArmed), effects)
}
