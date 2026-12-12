package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

/** Whether a move from the touch-down point is the upward swipe of the gestures spec (rule 5). */
internal fun isUpwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy < 0f && abs(dy) > config.verticalBias * abs(dx)

/** The mirror of [isUpwardSwipe]: a downward swipe of the gestures spec (rules 5 and 6). */
internal fun isDownwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy > 0f && abs(dy) > config.verticalBias * abs(dx)

/**
 * Moves the swipe to [rise] pixels in its own direction from where the finger came down; arming it once it has
 * travelled far enough. Falling back below the mark disarms it, so a swipe that returns asks for nothing.
 */
internal fun ArbiterState.EmptySpaceSwipe.rise(rise: Float, config: ArbiterConfig): ArbiterTransition {
    val nowArmed = rise >= config.swipeArmDistance
    val effects = if (nowArmed && !armed) {
        listOf(if (downward) ArbiterEffect.EmptySpaceSwipeDownArmed else ArbiterEffect.EmptySpaceSwipeUpArmed)
    } else {
        emptyList()
    }
    return ArbiterTransition(copy(armed = nowArmed), effects)
}
