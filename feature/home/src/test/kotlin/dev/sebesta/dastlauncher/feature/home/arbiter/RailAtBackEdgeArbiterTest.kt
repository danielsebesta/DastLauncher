package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailAtBackEdgeArbiterTest {
    private val config = ArbiterConfig(slop = 20f, swipeArmDistance = 100f, thumbSide = ThumbSide.Right)
    private val effects = mutableListOf<ArbiterEffect>()
    private var state: ArbiterState = ArbiterState.Idle

    private fun feed(vararg inputs: ArbiterInput) = inputs.forEach { input ->
        val transition = TouchArbiter.reduce(state, input, config)
        state = transition.state
        effects += transition.effects
    }

    private fun down() = feed(ArbiterInput.Down(1, 1050f, 700f, TouchTarget.RailAtBackEdge))

    @Test
    fun aTouchWhereBackStartsMovesNothingYetAndIsHiddenFromTheList() {
        down()

        assertTrue(effects.isEmpty())
        assertTrue(state.consumesTouches)
    }

    @Test
    fun aSwipeTheSystemTakesForBackNeverReachesTheRail() {
        down()
        feed(ArbiterInput.Move(1, 1040f, 702f), ArbiterInput.Move(1, 960f, 710f), ArbiterInput.Cancel)

        assertTrue(effects.isEmpty())
        assertEquals(ArbiterState.Idle, state)
    }

    @Test
    fun movingAlongTheLettersStartsTheScrubAtTheFinger() {
        down()
        feed(ArbiterInput.Move(1, 1049f, 715f), ArbiterInput.Move(1, 1045f, 730f), ArbiterInput.Move(1, 1045f, 800f))

        assertEquals(listOf(ArbiterEffect.RailDown(1045f, 730f), ArbiterEffect.RailMove(1045f, 800f)), effects)
        assertEquals(ArbiterState.RailOwned(1), state)
    }

    @Test
    fun aTapStillChoosesItsLetter() {
        down()
        feed(ArbiterInput.Move(1, 1048f, 703f), ArbiterInput.Up(1))

        assertEquals(listOf(ArbiterEffect.RailDown(1048f, 703f), ArbiterEffect.RailUp), effects)
        assertEquals(ArbiterState.Idle, state)
    }

    @Test
    fun aFingerThatRestsOnALetterChoosesIt() {
        down()
        feed(ArbiterInput.Move(1, 1047f, 702f), ArbiterInput.HoldElapsed)

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.RailDown(1047f, 702f)), effects)
        assertEquals(ArbiterState.RailOwned(1), state)
    }

    @Test
    fun aSlowBackSwipeKeepsTheRailWaitingUntilTheSystemGivesItUp() {
        down()
        feed(ArbiterInput.Move(1, 1040f, 702f), ArbiterInput.HoldElapsed)
        assertTrue(effects.isEmpty())

        feed(ArbiterInput.LongPressElapsed)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.RailDown(1040f, 702f)), effects)
    }

    @Test
    fun holdingChangesNothingForAnyOtherTouch() {
        feed(ArbiterInput.Down(1, 300f, 700f, TouchTarget.Row("row")))
        val before = state
        feed(ArbiterInput.HoldElapsed)

        assertEquals(before, state)
        assertTrue(effects.isEmpty())
    }
}
