package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

internal fun isUpwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy < 0f && abs(dy) > config.verticalBias * abs(dx)

internal fun isDownwardSwipe(dx: Float, dy: Float, config: ArbiterConfig): Boolean =
    dy > 0f && abs(dy) > config.verticalBias * abs(dx)

internal fun ArbiterState.EmptySpaceSwipe.risenTo(rise: Float): ArbiterTransition = ArbiterTransition(
    copy(rise = rise),
    listOf(ArbiterEffect.EmptySpaceSwipePulled(if (downward) rise else -rise, downward)),
)

internal fun ArbiterState.EmptySpaceSwipe.released(velocityY: Float, config: ArbiterConfig): ArbiterTransition {
    val committed = if (downward) {
        ArbiterEffect.EmptySpaceSwipeDownCommitted
    } else {
        ArbiterEffect.EmptySpaceSwipeUpCommitted
    }
    val speed = if (downward) velocityY else -velocityY
    return ArbiterTransition(ArbiterState.Idle, if (isDeliberate(speed, config)) listOf(committed) else emptyList())
}

private fun ArbiterState.EmptySpaceSwipe.isDeliberate(speed: Float, config: ArbiterConfig): Boolean = when {
    speed <= -config.flingVelocity -> false
    rise >= config.swipeArmDistance -> true
    else -> rise >= config.flingDistance && speed >= config.flingVelocity
}
