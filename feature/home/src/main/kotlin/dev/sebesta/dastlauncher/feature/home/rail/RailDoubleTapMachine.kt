package dev.sebesta.dastlauncher.feature.home.rail

import kotlin.math.hypot

/**
 * Configuration for detecting a rail double-tap (parity X4) without delaying touch-down selection or breaking scrubs.
 *
 * @property enabled true when the user opted in to locking on rail double-tap.
 * @property touchSlop distance in px beyond which a touch becomes a scrub rather than a tap.
 * @property doubleTapSlop maximum distance in px between the first and second tap's down positions.
 * @property doubleTapTimeoutMs maximum gap in ms between the first tap's lift and the second tap's down.
 * @property longPressTimeoutMs maximum duration in ms for either tap to still count as a quick tap.
 */
internal data class RailDoubleTapConfig(
    val enabled: Boolean = false,
    val touchSlop: Float = 0f,
    val doubleTapSlop: Float = 0f,
    val doubleTapTimeoutMs: Long = DEFAULT_DOUBLE_TAP_TIMEOUT_MS,
    val longPressTimeoutMs: Long = DEFAULT_LONG_PRESS_TIMEOUT_MS,
) {
    companion object {
        const val DEFAULT_DOUBLE_TAP_TIMEOUT_MS = 300L
        const val DEFAULT_LONG_PRESS_TIMEOUT_MS = 400L
    }
}

internal data class RailFirstTap(val x: Float, val y: Float, val upTimeMs: Long)

internal sealed interface RailDoubleTapState {
    val pendingFirstTap: RailFirstTap?

    data class Idle(override val pendingFirstTap: RailFirstTap? = null) : RailDoubleTapState

    data class FirstOrScrub(
        val downX: Float,
        val downY: Float,
        val downTimeMs: Long,
        val isTapCandidate: Boolean,
        override val pendingFirstTap: RailFirstTap? = null,
    ) : RailDoubleTapState

    data class PendingSecondTap(
        val downX: Float,
        val downY: Float,
        val downTimeMs: Long,
        override val pendingFirstTap: RailFirstTap? = null,
    ) : RailDoubleTapState
}

internal sealed interface RailDoubleTapInput {
    data class Down(val x: Float, val y: Float, val timeMs: Long) : RailDoubleTapInput

    data class Move(val x: Float, val y: Float, val timeMs: Long) : RailDoubleTapInput

    data class Up(val timeMs: Long) : RailDoubleTapInput

    data object Cancel : RailDoubleTapInput
}

internal sealed interface RailDoubleTapEffect {
    data object CapturePreTapState : RailDoubleTapEffect

    data class ForwardDown(val x: Float, val y: Float) : RailDoubleTapEffect

    data class ForwardMove(val x: Float, val y: Float) : RailDoubleTapEffect

    data object ForwardUp : RailDoubleTapEffect

    data object ForwardCancel : RailDoubleTapEffect

    data object RestorePreTapState : RailDoubleTapEffect

    data object DoubleTapCommitted : RailDoubleTapEffect
}

internal data class RailDoubleTapTransition(
    val state: RailDoubleTapState,
    val effects: List<RailDoubleTapEffect> = emptyList(),
)

/**
 * Pure state machine for opt-in rail double-tap (parity X4).
 *
 * First touch selects on touch-down immediately so single taps and scrubs have zero delay. A second touch within
 * [RailDoubleTapConfig.doubleTapTimeoutMs] and [RailDoubleTapConfig.doubleTapSlop] holds off jumping letters a second
 * time: if the user lifts quickly it restores the pre-tap column state and emits
 * [RailDoubleTapEffect.DoubleTapCommitted]; if the user moves past slop it forwards the deferred touch-down and
 * scrubs normally.
 */
internal object RailDoubleTapMachine {
    fun reduce(
        state: RailDoubleTapState,
        input: RailDoubleTapInput,
        config: RailDoubleTapConfig,
    ): RailDoubleTapTransition {
        if (!config.enabled) return passthrough(input)
        return when (input) {
            is RailDoubleTapInput.Down -> onDown(state, input, config)
            is RailDoubleTapInput.Move -> onMove(state, input, config)
            is RailDoubleTapInput.Up -> onUp(state, input, config)
            RailDoubleTapInput.Cancel -> onCancel(state)
        }
    }

    private fun passthrough(input: RailDoubleTapInput): RailDoubleTapTransition {
        val effect = when (input) {
            is RailDoubleTapInput.Down -> RailDoubleTapEffect.ForwardDown(input.x, input.y)
            is RailDoubleTapInput.Move -> RailDoubleTapEffect.ForwardMove(input.x, input.y)
            is RailDoubleTapInput.Up -> RailDoubleTapEffect.ForwardUp
            RailDoubleTapInput.Cancel -> RailDoubleTapEffect.ForwardCancel
        }
        return RailDoubleTapTransition(RailDoubleTapState.Idle(), listOf(effect))
    }

    private fun onDown(
        state: RailDoubleTapState,
        input: RailDoubleTapInput.Down,
        config: RailDoubleTapConfig,
    ): RailDoubleTapTransition {
        if (state !is RailDoubleTapState.Idle) return RailDoubleTapTransition(state)
        val first = state.pendingFirstTap
        val isSecondTap = first != null &&
            input.timeMs - first.upTimeMs <= config.doubleTapTimeoutMs &&
            hypot(input.x - first.x, input.y - first.y) <= config.doubleTapSlop
        return if (isSecondTap) {
            RailDoubleTapTransition(RailDoubleTapState.PendingSecondTap(input.x, input.y, input.timeMs))
        } else {
            RailDoubleTapTransition(
                RailDoubleTapState.FirstOrScrub(input.x, input.y, input.timeMs, isTapCandidate = true),
                listOf(
                    RailDoubleTapEffect.CapturePreTapState,
                    RailDoubleTapEffect.ForwardDown(input.x, input.y),
                ),
            )
        }
    }

    private fun onMove(
        state: RailDoubleTapState,
        input: RailDoubleTapInput.Move,
        config: RailDoubleTapConfig,
    ): RailDoubleTapTransition = when (state) {
        is RailDoubleTapState.Idle -> RailDoubleTapTransition(state)

        is RailDoubleTapState.FirstOrScrub -> {
            val movedPastSlop = hypot(input.x - state.downX, input.y - state.downY) > config.touchSlop
            val stillTap = state.isTapCandidate &&
                !movedPastSlop &&
                input.timeMs - state.downTimeMs < config.longPressTimeoutMs
            RailDoubleTapTransition(
                state.copy(isTapCandidate = stillTap),
                listOf(RailDoubleTapEffect.ForwardMove(input.x, input.y)),
            )
        }

        is RailDoubleTapState.PendingSecondTap -> {
            val movedPastSlop = hypot(input.x - state.downX, input.y - state.downY) > config.touchSlop
            val heldTooLong = input.timeMs - state.downTimeMs >= config.longPressTimeoutMs
            if (movedPastSlop || heldTooLong) {
                RailDoubleTapTransition(
                    RailDoubleTapState.FirstOrScrub(
                        downX = state.downX,
                        downY = state.downY,
                        downTimeMs = state.downTimeMs,
                        isTapCandidate = false,
                    ),
                    listOf(
                        RailDoubleTapEffect.ForwardDown(state.downX, state.downY),
                        RailDoubleTapEffect.ForwardMove(input.x, input.y),
                    ),
                )
            } else {
                RailDoubleTapTransition(state)
            }
        }
    }

    private fun onUp(
        state: RailDoubleTapState,
        input: RailDoubleTapInput.Up,
        config: RailDoubleTapConfig,
    ): RailDoubleTapTransition = when (state) {
        is RailDoubleTapState.Idle -> RailDoubleTapTransition(state)

        is RailDoubleTapState.FirstOrScrub -> {
            val quickTap = state.isTapCandidate && input.timeMs - state.downTimeMs < config.longPressTimeoutMs
            val nextPending = if (quickTap) RailFirstTap(state.downX, state.downY, input.timeMs) else null
            RailDoubleTapTransition(
                RailDoubleTapState.Idle(pendingFirstTap = nextPending),
                listOf(RailDoubleTapEffect.ForwardUp),
            )
        }

        is RailDoubleTapState.PendingSecondTap -> {
            if (input.timeMs - state.downTimeMs < config.longPressTimeoutMs) {
                RailDoubleTapTransition(
                    RailDoubleTapState.Idle(),
                    listOf(
                        RailDoubleTapEffect.RestorePreTapState,
                        RailDoubleTapEffect.DoubleTapCommitted,
                    ),
                )
            } else {
                RailDoubleTapTransition(
                    RailDoubleTapState.Idle(),
                    listOf(
                        RailDoubleTapEffect.ForwardDown(state.downX, state.downY),
                        RailDoubleTapEffect.ForwardUp,
                    ),
                )
            }
        }
    }

    private fun onCancel(state: RailDoubleTapState): RailDoubleTapTransition = when (state) {
        is RailDoubleTapState.Idle -> RailDoubleTapTransition(RailDoubleTapState.Idle())

        is RailDoubleTapState.FirstOrScrub ->
            RailDoubleTapTransition(RailDoubleTapState.Idle(), listOf(RailDoubleTapEffect.ForwardCancel))

        is RailDoubleTapState.PendingSecondTap ->
            RailDoubleTapTransition(RailDoubleTapState.Idle(), listOf(RailDoubleTapEffect.RestorePreTapState))
    }
}
