package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

private const val LEAN_SLOP_SHARE = 0.25f

internal fun ArbiterState.RailWaiting.movedTo(x: Float, y: Float, config: ArbiterConfig): ArbiterTransition {
    val moved = copy(x = x, y = y)
    return if (moved.along > config.slop && moved.along > moved.sideways) moved.taken() else ArbiterTransition(moved)
}

internal fun ArbiterState.RailWaiting.held(config: ArbiterConfig): ArbiterTransition {
    val leansTowardBack = sideways > config.slop * LEAN_SLOP_SHARE && sideways > along
    return if (leansTowardBack) ArbiterTransition(this) else taken()
}

internal fun ArbiterState.RailWaiting.taken(): ArbiterTransition =
    ArbiterTransition(ArbiterState.RailOwned(pointer), touchSoFar())

internal fun ArbiterState.RailWaiting.tapped(): ArbiterTransition =
    ArbiterTransition(ArbiterState.Idle, touchSoFar() + ArbiterEffect.RailUp)

private fun ArbiterState.RailWaiting.touchSoFar(): List<ArbiterEffect> =
    listOf(ArbiterEffect.RailDown(downX, downY), ArbiterEffect.RailMove(x, y))

private val ArbiterState.RailWaiting.along: Float get() = abs(y - downY)

private val ArbiterState.RailWaiting.sideways: Float get() = abs(x - downX)
