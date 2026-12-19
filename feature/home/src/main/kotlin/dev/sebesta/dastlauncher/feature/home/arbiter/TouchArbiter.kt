package dev.sebesta.dastlauncher.feature.home.arbiter

import kotlin.math.abs

/**
 * Decides which part of home owns a touch (home and rail spec, section 2.5). It is a pure function of the
 * current state and one input, so every rule is tested without a screen.
 */
internal object TouchArbiter {
    fun reduce(state: ArbiterState, input: ArbiterInput, config: ArbiterConfig): ArbiterTransition = when (input) {
        is ArbiterInput.Down -> down(state, input)
        is ArbiterInput.Move -> if (input.pointer == state.pointer) move(state, input, config) else unchanged(state)
        is ArbiterInput.Up -> if (input.pointer == state.pointer) up(state, config) else unchanged(state)
        ArbiterInput.LongPressElapsed -> longPress(state, config)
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

            TouchTarget.ActionButton, TouchTarget.Header, TouchTarget.Editor ->
                ArbiterTransition(ArbiterState.ButtonOwned(input.pointer))

            else -> ArbiterTransition(ArbiterState.Undecided(input.pointer, input.x, input.y, input.target))
        }
    }

    private fun move(state: ArbiterState, input: ArbiterInput.Move, config: ArbiterConfig): ArbiterTransition =
        when (state) {
            is ArbiterState.Undecided -> decide(state, input, config)

            is ArbiterState.RailOwned -> ArbiterTransition(state, listOf(ArbiterEffect.RailMove(input.x, input.y)))

            is ArbiterState.RowSwipe -> swipe(state, state.pullAt(input.x, config), config)

            is ArbiterState.RowLongPress -> drag(state, input, config)

            is ArbiterState.EmptySpaceSwipe ->
                state.rise(if (state.downward) input.y - state.downY else state.downY - input.y, config)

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
            target == TouchTarget.Widget -> ArbiterTransition(ArbiterState.WidgetOwned(state.pointer))

            isUpwardSwipe(dx, dy, config) && config.swipeUpOpensSearch(target) -> {
                val started = ArbiterState.EmptySpaceSwipe(state.pointer, state.downY, armed = false)
                started.rise(-dy, config)
            }

            // At rest the column cannot scroll down, so a downward swipe anywhere but the rail is home's (rule 6).
            // A touch that began on the rail never reaches Undecided, and while the column is scrolled away a
            // downward move scrolls it instead.
            config.atRest && isDownwardSwipe(dx, dy, config) -> {
                val started = ArbiterState.EmptySpaceSwipe(state.pointer, state.downY, armed = false, downward = true)
                started.rise(dy, config)
            }

            !horizontal -> vertical(state, dy, config)

            target == TouchTarget.Card -> ArbiterTransition(ArbiterState.ButtonOwned(state.pointer))

            // A suggested row dismisses its suggestion on a sideways swipe either way, so it claims both
            // directions even when the bindings there are Nothing (parity H5).
            target is TouchTarget.Row && (target.suggestion || rowSwipeClaimed(dx, config)) -> {
                val started = ArbiterState.RowSwipe(
                    state.pointer,
                    target.key,
                    state.downX,
                    pull = 0f,
                    armed = false,
                    towardThumb = dx * config.thumbSide.edgeSign > 0f,
                )
                swipe(started, started.pullAt(input.x, config), config)
            }

            else -> ArbiterTransition(ArbiterState.Unowned(state.pointer))
        }
    }

    /**
     * Vertical movement in the column scrolls it, except downward at rest, where there is nothing to scroll. In the
     * header zone it has no owner here (home and rail spec rule 41).
     */
    private fun vertical(state: ArbiterState.Undecided, dy: Float, config: ArbiterConfig): ArbiterTransition {
        val owned = state.target != TouchTarget.Other && !(config.atRest && dy > 0f)
        return ArbiterTransition(
            if (owned) ArbiterState.ListOwned(state.pointer) else ArbiterState.Unowned(state.pointer),
        )
    }

    /**
     * Movement after a long-press on a favourite row. A hold stays a hold until the finger moves vertically
     * beyond the slop: sideways travel never starts the drag, and once dragging the row owns the touch, so a
     * later sideways wobble cannot hand it back (rule 43a).
     */
    private fun drag(
        state: ArbiterState.RowLongPress,
        input: ArbiterInput.Move,
        config: ArbiterConfig,
    ): ArbiterTransition {
        if (!state.favourite) return unchanged(state)
        val dy = input.y - state.downY
        val dx = input.x - state.downX
        val vertical = abs(dx) < config.horizontalBias * abs(dy)
        val dragging = state.dragging || (abs(dy) > config.slop && vertical)
        val next = state.copy(dragging = dragging, offsetY = dy)
        val effects = if (dragging) listOf(ArbiterEffect.DragMoved(state.key, dy)) else emptyList()
        return ArbiterTransition(next, effects)
    }

    private fun swipe(state: ArbiterState.RowSwipe, pull: Float, config: ArbiterConfig): ArbiterTransition {
        val armed = pull >= config.swipeArmDistance
        val effects = buildList {
            if (pull != state.pull) add(ArbiterEffect.SwipeMoved(state.key, pull, state.towardThumb))
            if (armed && !state.armed) add(ArbiterEffect.SwipeArmed(state.key))
            if (!armed && state.armed) add(ArbiterEffect.SwipeDisarmed(state.key))
        }
        return ArbiterTransition(state.copy(pull = pull, armed = armed), effects)
    }

    private fun up(state: ArbiterState, config: ArbiterConfig): ArbiterTransition = when (state) {
        ArbiterState.Idle -> unchanged(state)

        is ArbiterState.Undecided -> ArbiterTransition(ArbiterState.Idle, state.emptySpaceTapEffects(config))

        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailUp))

        is ArbiterState.RowSwipe -> {
            val effect = if (state.armed) {
                ArbiterEffect.SwipeCommitted(state.key, state.towardThumb)
            } else {
                ArbiterEffect.SwipeCancelled(state.key)
            }
            ArbiterTransition(ArbiterState.Idle, listOf(effect))
        }

        is ArbiterState.RowLongPress -> ArbiterTransition(ArbiterState.Idle, state.upEffects())

        is ArbiterState.EmptySpaceSwipe -> ArbiterTransition(
            ArbiterState.Idle,
            when {
                !state.armed -> emptyList()
                state.downward -> listOf(ArbiterEffect.EmptySpaceSwipeDownCommitted)
                else -> listOf(ArbiterEffect.EmptySpaceSwipeUpCommitted)
            },
        )

        else -> ArbiterTransition(ArbiterState.Idle)
    }

    private fun longPress(state: ArbiterState, config: ArbiterConfig): ArbiterTransition {
        if (state !is ArbiterState.Undecided) return unchanged(state)
        val pointer = state.pointer
        return when (val target = state.target) {
            is TouchTarget.Row -> {
                val armed = ArbiterState.RowLongPress(
                    pointer,
                    target.key,
                    state.downX,
                    state.downY,
                    favourite = target.favourite,
                )
                val effect = if (target.favourite) {
                    ArbiterEffect.DragArmed(target.key)
                } else {
                    ArbiterEffect.LongPressed(target.key)
                }
                ArbiterTransition(
                    armed,
                    if (target.favourite) listOf(ArbiterEffect.LongPressed(target.key), effect) else listOf(effect),
                )
            }

            TouchTarget.Widget ->
                ArbiterTransition(ArbiterState.WidgetLongPress(pointer), listOf(ArbiterEffect.WidgetLongPressed))

            TouchTarget.Other, TouchTarget.Gap -> {
                val effects = if (config.atRest) listOf(ArbiterEffect.EmptySpaceLongPressed) else emptyList()
                ArbiterTransition(ArbiterState.Unowned(pointer), effects)
            }

            TouchTarget.Card -> ArbiterTransition(ArbiterState.ButtonOwned(state.pointer))

            TouchTarget.Rail, TouchTarget.ActionButton, TouchTarget.Header, TouchTarget.Editor ->
                ArbiterTransition(ArbiterState.Unowned(pointer))
        }
    }

    private fun cancel(state: ArbiterState): ArbiterTransition = when (state) {
        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailCancel))

        is ArbiterState.RowSwipe ->
            ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.SwipeCancelled(state.key)))

        is ArbiterState.RowLongPress -> ArbiterTransition(
            ArbiterState.Idle,
            if (state.favourite) listOf(ArbiterEffect.DragCancelled(state.key)) else emptyList(),
        )

        else -> ArbiterTransition(ArbiterState.Idle)
    }
}
