package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule

internal object TouchArbiter {
    fun reduce(state: ArbiterState, input: ArbiterInput, config: ArbiterConfig): ArbiterTransition = when (input) {
        is ArbiterInput.Down -> down(state, input)
        is ArbiterInput.Move -> if (input.pointer == state.pointer) move(state, input, config) else unchanged(state)
        is ArbiterInput.Up -> if (input.pointer == state.pointer) up(state, input, config) else unchanged(state)
        ArbiterInput.HoldElapsed -> if (state is ArbiterState.RailWaiting) state.held(config) else unchanged(state)
        ArbiterInput.LongPressElapsed -> longPress(state, config)
        ArbiterInput.Cancel -> cancel(state)
    }

    private fun unchanged(state: ArbiterState) = ArbiterTransition(state)

    private fun down(state: ArbiterState, input: ArbiterInput.Down): ArbiterTransition {
        if (state != ArbiterState.Idle) return unchanged(state)
        return when (val target = input.target) {
            TouchTarget.Rail -> ArbiterTransition(
                ArbiterState.RailOwned(input.pointer),
                listOf(ArbiterEffect.RailDown(input.x, input.y)),
            )

            TouchTarget.RailAtBackEdge ->
                ArbiterTransition(ArbiterState.RailWaiting(input.pointer, input.x, input.y))

            is TouchTarget.RowInRailZone ->
                ArbiterTransition(ArbiterState.RowOrRail(input.pointer, input.x, input.y, target.row))

            TouchTarget.ActionButton, TouchTarget.Editor ->
                ArbiterTransition(ArbiterState.ButtonOwned(input.pointer))

            else -> ArbiterTransition(ArbiterState.Undecided(input.pointer, input.x, input.y, target))
        }
    }

    private fun move(state: ArbiterState, input: ArbiterInput.Move, config: ArbiterConfig): ArbiterTransition =
        when (state) {
            is ArbiterState.Undecided -> decide(state, input, config)

            is ArbiterState.RailOwned -> ArbiterTransition(state, listOf(ArbiterEffect.RailMove(input.x, input.y)))

            is ArbiterState.RailWaiting -> state.movedTo(input.x, input.y, config)

            is ArbiterState.RowOrRail -> when {
                state.staysInPlace(input.x, input.y, config) -> unchanged(state)
                state.slidesAlongTheRail(input.x, input.y) -> state.takenByTheRail(input.x, input.y)
                else -> decide(state.asRowTouch(), input, config)
            }

            is ArbiterState.RowSwipe -> swipe(state, state.pullAt(input.x, config), config)

            is ArbiterState.RowLongPress -> unchanged(state)

            is ArbiterState.EmptySpaceSwipe ->
                state.risenTo(if (state.downward) input.y - state.downY else state.downY - input.y)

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
        val horizontal = RowSwipeRule.isSideways(dx, dy, config.horizontalBias)
        val target = state.target
        return when {
            target == TouchTarget.Widget -> ArbiterTransition(ArbiterState.WidgetOwned(state.pointer))

            isUpwardSwipe(dx, dy, config) && config.swipeUpOpensSearch(target) ->
                ArbiterState.EmptySpaceSwipe(state.pointer, state.downY).risenTo(-dy)

            config.atRest && isDownwardSwipe(dx, dy, config) ->
                ArbiterState.EmptySpaceSwipe(state.pointer, state.downY, downward = true).risenTo(dy)

            !horizontal -> vertical(state, dy, config)

            target == TouchTarget.Card -> ArbiterTransition(ArbiterState.ButtonOwned(state.pointer))

            target is TouchTarget.Row && (target.suggestion || rowSwipeClaimed(dx, config)) -> {
                val towardThumb = dx * config.thumbSide.edgeSign > 0f
                val started = ArbiterState.RowSwipe(
                    state.pointer,
                    target.key,
                    state.downX,
                    pull = 0f,
                    armed = false,
                    towardThumb = towardThumb,
                    opensPopup = config.opensPopup(target, towardThumb),
                )
                swipe(started, started.pullAt(input.x, config), config)
            }

            else -> ArbiterTransition(ArbiterState.Unowned(state.pointer))
        }
    }

    private fun vertical(state: ArbiterState.Undecided, dy: Float, config: ArbiterConfig): ArbiterTransition {
        val owned = state.target != TouchTarget.Other && !(config.atRest && dy > 0f)
        return ArbiterTransition(
            if (owned) ArbiterState.ListOwned(state.pointer) else ArbiterState.Unowned(state.pointer),
        )
    }

    private fun swipe(state: ArbiterState.RowSwipe, pull: Float, config: ArbiterConfig): ArbiterTransition {
        val armed = state.isArmedAt(pull, config)
        val effects = buildList {
            if (pull != state.pull) add(ArbiterEffect.SwipeMoved(state.key, pull, state.towardThumb))
            if (armed && !state.armed) add(ArbiterEffect.SwipeArmed(state.key, state.opensPopup))
            if (!armed && state.armed) add(ArbiterEffect.SwipeDisarmed(state.key, state.opensPopup))
        }
        return ArbiterTransition(state.copy(pull = pull, armed = armed), effects)
    }

    private fun up(
        state: ArbiterState,
        input: ArbiterInput.Up,
        config: ArbiterConfig,
    ): ArbiterTransition = when (state) {
        ArbiterState.Idle -> unchanged(state)

        is ArbiterState.Undecided -> ArbiterTransition(ArbiterState.Idle, state.emptySpaceTapEffects(config))

        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailUp))

        is ArbiterState.RailWaiting -> state.tapped()

        is ArbiterState.RowSwipe -> {
            val effect = if (state.armed) {
                ArbiterEffect.SwipeCommitted(state.key, state.towardThumb, state.opensPopup)
            } else {
                ArbiterEffect.SwipeCancelled(state.key, state.opensPopup)
            }
            ArbiterTransition(ArbiterState.Idle, listOf(effect))
        }

        is ArbiterState.RowLongPress -> ArbiterTransition(ArbiterState.Idle)

        is ArbiterState.EmptySpaceSwipe -> state.released(input.velocityY, config)

        else -> ArbiterTransition(ArbiterState.Idle)
    }

    private fun longPress(state: ArbiterState, config: ArbiterConfig): ArbiterTransition {
        if (state is ArbiterState.RailWaiting) return state.taken()
        if (state is ArbiterState.RowOrRail) return longPress(state.asRowTouch(), config)
        if (state !is ArbiterState.Undecided) return unchanged(state)
        val pointer = state.pointer
        return when (val target = state.target) {
            is TouchTarget.Row -> {
                val armed = ArbiterState.RowLongPress(
                    pointer,
                    target.key,
                    state.downX,
                    state.downY,
                )
                ArbiterTransition(armed, listOf(ArbiterEffect.LongPressed(target.key)))
            }

            TouchTarget.Widget ->
                ArbiterTransition(ArbiterState.WidgetLongPress(pointer), listOf(ArbiterEffect.WidgetLongPressed))

            TouchTarget.Other, TouchTarget.Gap -> {
                val effects = if (config.atRest) listOf(ArbiterEffect.EmptySpaceLongPressed) else emptyList()
                ArbiterTransition(ArbiterState.Unowned(pointer), effects)
            }

            TouchTarget.Card -> ArbiterTransition(ArbiterState.ButtonOwned(state.pointer))

            TouchTarget.Header -> unchanged(state)

            TouchTarget.Rail, TouchTarget.RailAtBackEdge, is TouchTarget.RowInRailZone,
            TouchTarget.ActionButton, TouchTarget.Editor,
            ->
                ArbiterTransition(ArbiterState.Unowned(pointer))
        }
    }

    private fun cancel(state: ArbiterState): ArbiterTransition = when (state) {
        is ArbiterState.RailOwned -> ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.RailCancel))

        is ArbiterState.RowSwipe ->
            ArbiterTransition(ArbiterState.Idle, listOf(ArbiterEffect.SwipeCancelled(state.key, state.opensPopup)))

        is ArbiterState.RowLongPress -> ArbiterTransition(ArbiterState.Idle)

        else -> ArbiterTransition(ArbiterState.Idle)
    }
}
