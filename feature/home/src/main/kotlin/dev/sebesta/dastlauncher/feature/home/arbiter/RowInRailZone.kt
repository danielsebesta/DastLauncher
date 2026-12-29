package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs
import kotlin.math.hypot

internal fun ArbiterState.RowOrRail.staysInPlace(x: Float, y: Float, config: ArbiterConfig): Boolean =
    hypot(x - downX, y - downY) <= config.slop

internal fun ArbiterState.RowOrRail.slidesAlongTheRail(x: Float, y: Float): Boolean = abs(y - downY) > abs(x - downX)

internal fun ArbiterState.RowOrRail.takenByTheRail(x: Float, y: Float): ArbiterTransition = ArbiterTransition(
    ArbiterState.RailOwned(pointer),
    listOf(ArbiterEffect.RailDown(downX, downY), ArbiterEffect.RailMove(x, y)),
)

internal fun ArbiterState.RowOrRail.asRowTouch(): ArbiterState.Undecided =
    ArbiterState.Undecided(pointer, downX, downY, row)
