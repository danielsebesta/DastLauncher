package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailDoubleTapMachineTest {
    private val enabledConfig = RailDoubleTapConfig(
        enabled = true,
        touchSlop = 10f,
        doubleTapSlop = 40f,
        doubleTapTimeoutMs = 300L,
        longPressTimeoutMs = 400L,
    )

    private class Run(private val config: RailDoubleTapConfig) {
        var state: RailDoubleTapState = RailDoubleTapState.Idle()
        val effects = mutableListOf<RailDoubleTapEffect>()

        fun feed(input: RailDoubleTapInput) = apply {
            val transition = RailDoubleTapMachine.reduce(state, input, config)
            state = transition.state
            effects += transition.effects
        }

        fun down(x: Float = 1000f, y: Float = 500f, timeMs: Long) = feed(RailDoubleTapInput.Down(x, y, timeMs))

        fun move(x: Float = 1000f, y: Float = 500f, timeMs: Long) = feed(RailDoubleTapInput.Move(x, y, timeMs))

        fun up(timeMs: Long) = feed(RailDoubleTapInput.Up(timeMs))

        fun cancel() = feed(RailDoubleTapInput.Cancel)

        fun clearEffects() = apply { effects.clear() }
    }

    @Test
    fun whenDisabledEveryInputPassesStraightThrough() {
        val run = Run(enabledConfig.copy(enabled = false))
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 50L)
            .down(y = 500f, timeMs = 120L)
            .up(timeMs = 170L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
                RailDoubleTapEffect.ForwardUp,
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
                RailDoubleTapEffect.ForwardUp,
            ),
            run.effects,
        )
    }

    @Test
    fun firstTapSelectsOnTouchDownWithoutDelay() {
        val run = Run(enabledConfig).down(y = 500f, timeMs = 10L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.CapturePreTapState,
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
            ),
            run.effects,
        )
    }

    @Test
    fun quickDoubleTapDoesNotJumpAgainAndRestoresPreTapStateBeforeLocking() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 510f, timeMs = 150L)

        // Second touch-down must not forward a second jump while within double-tap window and slop.
        assertTrue(run.effects.isEmpty())

        run.up(timeMs = 210L)
        assertEquals(
            listOf(
                RailDoubleTapEffect.RestorePreTapState,
                RailDoubleTapEffect.DoubleTapCommitted,
            ),
            run.effects,
        )
    }

    @Test
    fun scrubbingOnTheFirstTouchPreventsDoubleTapOnTheNextTouch() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .move(y = 540f, timeMs = 30L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 540f, timeMs = 120L)
            .up(timeMs = 160L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.CapturePreTapState,
                RailDoubleTapEffect.ForwardDown(1000f, 540f),
                RailDoubleTapEffect.ForwardUp,
            ),
            run.effects,
        )
    }

    @Test
    fun secondTapAfterDoubleTapTimeoutStartsAFreshSelection() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 500f, timeMs = 361L)
            .up(timeMs = 400L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.CapturePreTapState,
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
                RailDoubleTapEffect.ForwardUp,
            ),
            run.effects,
        )
    }

    @Test
    fun secondTapOutsideDoubleTapSlopSelectsTheNewLetterImmediately() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 700f, timeMs = 150L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.CapturePreTapState,
                RailDoubleTapEffect.ForwardDown(1000f, 700f),
            ),
            run.effects,
        )
    }

    @Test
    fun movingPastSlopOnTheSecondTouchTurnsIntoANormalScrub() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 500f, timeMs = 150L)
            .move(y = 530f, timeMs = 180L)
            .up(timeMs = 240L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
                RailDoubleTapEffect.ForwardMove(1000f, 530f),
                RailDoubleTapEffect.ForwardUp,
            ),
            run.effects,
        )
    }

    @Test
    fun holdingTheSecondTouchPastLongPressDoesNotLock() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 500f, timeMs = 150L)
            .up(timeMs = 600L)

        assertEquals(
            listOf(
                RailDoubleTapEffect.ForwardDown(1000f, 500f),
                RailDoubleTapEffect.ForwardUp,
            ),
            run.effects,
        )
    }

    @Test
    fun systemCancelDuringSecondTapRestoresPreTapStateWithoutLocking() {
        val run = Run(enabledConfig)
            .down(y = 500f, timeMs = 0L)
            .up(timeMs = 60L)
            .clearEffects()
            .down(y = 500f, timeMs = 150L)
            .cancel()

        assertEquals(listOf(RailDoubleTapEffect.RestorePreTapState), run.effects)
    }
}
