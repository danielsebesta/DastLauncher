package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs
import kotlin.math.max

/**
 * Decides which part of home owns a touch (home and rail spec, section 2.5). It is a pure function of the
 * current state and one input, so every rule is tested without a screen.
 */
internal object TouchArbiter {
    fun reduce(state: ArbiterState, input: ArbiterInput, config: ArbiterConfig): ArbiterTransition = when (input) {
        is ArbiterInput.Down -> down(state, input)
        is ArbiterInput.Move -> if (input.pointer == state.pointer) move(state, input, config) else unchanged(state)
        is ArbiterInput.Up -> if (input.pointer == state.pointer) up(state) else unchanged(state)
        ArbiterInput.LongPressElapsed -> longPress(state)
        ArbiterInput.Cancel -> cancel(state)
    }

    private fun unchanged(state: ArbiterState) = ArbiterTransition(state)

    private fun down(state: ArbiterState, input: ArbiterInput.Down): ArbiterTransition {
        if (state != ArbiterState.Idle) return unchanged(state)
        return when (input.target) {
            TouchTarget.Rail -> ArbiterTransition(
                ArbiterState.RailOwned(input.pointer),
                listOf(ArbiterEffect.RailDown(input.x, input.y)),
            )

            else -> ArbiterTransition(ArbiterState.Undecided(input.pointer, input.x, input.y, input.target))
        }
    }

    private fun move(state: ArbiterState, input: ArbiterInput.Move, config: ArbiterConfig): ArbiterTransition =
        when (state) {
            is ArbiterState.Undecided -> decide(state, input, config)
            is ArbiterState.RailOwned -> ArbiterTransition(state, listOf(ArbiterEffect.RailMove(input.x, input.y)))
            is ArbiterState.RowSwipe -> swipe(state, inwardPull(state.downX, input.x, config), config)
            else -> unchanged(state)
        }

    private fun decide(
        state: ArbiterState.Undecided,
        input: ArbiterInput.Move,
        config: ArbiterConfig,
    ): ArbiterTransition {
        val dx = input.x - state.downX
        val dy = input.y - state.downY
        if (dx * dx + dy * dy <= config.slop * config.slop) return unchanged(state)
        val horizontal = abs(dx) > config.horizontalBias * abs(dy)
        val target = state.target
        return when {
            !horizontal -> ArbiterTransition(ArbiterState.ListOwned(state.pointer))

            target is TouchTarget.Row && dx * config.thumbSide.inwardSign > 0f -> {
                val started = ArbiterState.RowSwipe(state.pointer, target.key, state.downX, inward = 0f, armed = false)
                swipe(started, inwardPull(state.downX, input.x, config), config)
            }

            else -> ArbiterTransition(ArbiterState.Unowned(state.pointer))
        }
    }

    /** How far toward the middle the finger is, after the slop, so the row does not jump when the swipe begins. */
    private fun inwardPull(downX: Float, x: Float, config: ArbiterConfig): Float =
        max(0f, (x - downX) * config.thumbSide.inwardSign - config.slop)

    private fun swipe(state: ArbiterState.RowSwipe, inward: Float, config: ArbiterConfig): ArbiterTransition {
        val armed = inward >= config.swipeArmDistance
        val effects = buildList {
            if (inward != state.inward) add(ArbiterEffect.SwipeMoved(state.key, inward))
            if (armed && !state.armed) add(ArbiterEffect.SwipeArmed(state.key))
            if (!armed && state.armed) add(ArbiterEffect.SwipeDisarmed(state.key))
        }
        return ArbiterTransition(state.copy(inward = inward, armed = armed), effects)
    }

    private fun up(state: ArbiterState): ArbiterTransition = when (state) {
        ArbiterState.Idle -> unchanged(state)

        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailUp))

        is ArbiterState.RowSwipe -> {
            val effect = if (state.armed) {
                ArbiterEffect.SwipeCommitted(state.key)
            } else {
                ArbiterEffect.SwipeCancelled(state.key)
            }
            ArbiterTransition(ArbiterState.Idle, listOf(effect))
        }

        else -> ArbiterTransition(ArbiterState.Idle)
    }

    private fun longPress(state: ArbiterState): ArbiterTransition {
        if (state !is ArbiterState.Undecided) return unchanged(state)
        val target = state.target
        return if (target is TouchTarget.Row) {
            ArbiterTransition(ArbiterState.RowLongPress(state.pointer), listOf(ArbiterEffect.LongPressed(target.key)))
        } else {
            ArbiterTransition(ArbiterState.Unowned(state.pointer))
        }
    }

    private fun cancel(state: ArbiterState): ArbiterTransition = when (state) {
        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailCancel))

        is ArbiterState.RowSwipe ->
            ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.SwipeCancelled(state.key)))

        else -> ArbiterTransition(ArbiterState.Idle)
    }
}
