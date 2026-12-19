package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

internal fun isUpwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy < 0f && abs(dy) > config.verticalBias * abs(dx)

internal fun isDownwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy > 0f && abs(dy) > config.verticalBias * abs(dx)

internal fun ArbiterState.EmptySpaceSwipe.rise(rise: Float, config: ArbiterConfig): ArbiterTransition {
    val nowArmed = rise >= config.swipeArmDistance
    val effects = if (nowArmed && !armed) {
        listOf(if (downward) ArbiterEffect.EmptySpaceSwipeDownArmed else ArbiterEffect.EmptySpaceSwipeUpArmed)
    } else {
        emptyList()
    }
    return ArbiterTransition(copy(armed = nowArmed), effects)
}
