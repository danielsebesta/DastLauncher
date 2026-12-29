package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RowInRailZoneArbiterTest {
    private val row = TouchTarget.Row("row", hasPopup = true)
    private var config = ArbiterConfig(slop = 20f, swipeArmDistance = 100f, thumbSide = ThumbSide.Right)
    private val effects = mutableListOf<ArbiterEffect>()
    private var state: ArbiterState = ArbiterState.Idle

    private fun feed(vararg inputs: ArbiterInput) = inputs.forEach { input ->
        val transition = TouchArbiter.reduce(state, input, config)
        state = transition.state
        effects += transition.effects
    }

    private fun down() = feed(ArbiterInput.Down(1, 40f, 700f, TouchTarget.RowInRailZone(row)))

    @Test
    fun theTouchIsOpenAndTheRowSeesIt() {
        down()
        feed(ArbiterInput.Move(1, 50f, 712f), ArbiterInput.HoldElapsed)

        assertEquals(ArbiterState.RowOrRail(1, 40f, 700f, row), state)
        assertFalse(state.consumesTouches)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun aTapIsLeftToTheRow() {
        down()
        feed(ArbiterInput.Up(1))

        assertEquals(ArbiterState.Idle, state)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun aLongPressBelongsToTheRow() {
        down()
        feed(ArbiterInput.HoldElapsed, ArbiterInput.LongPressElapsed, ArbiterInput.Move(1, 40f, 900f))

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.LongPressed("row")), effects)
        assertTrue(state is ArbiterState.RowLongPress)
    }

    @Test
    fun aSidewaysSwipeBelongsToTheRow() {
        down()
        feed(ArbiterInput.Move(1, 100f, 710f))

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeMoved("row", pull = 40f, towardThumb = true)), effects)
        assertTrue(state is ArbiterState.RowSwipe)
    }

    @Test
    fun aSwipeInADirectionThatDoesNothingStartsNoScrub() {
        config = config.copy(rowSwipeTowardThumb = false)
        down()
        feed(ArbiterInput.Move(1, 100f, 710f), ArbiterInput.Move(1, 100f, 900f))

        assertEquals(ArbiterState.Unowned(1), state)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun aSlideUpOrDownIsTheRailsFromWhereItBegan() {
        listOf(660f, 740f).forEach { y ->
            state = ArbiterState.Idle
            effects.clear()
            down()
            feed(ArbiterInput.Move(1, 50f, y), ArbiterInput.LongPressElapsed, ArbiterInput.Move(1, 200f, y))

            assertEquals(
                listOf(
                    ArbiterEffect.RailDown(40f, 700f),
                    ArbiterEffect.RailMove(50f, y),
                    ArbiterEffect.RailMove(200f, y),
                ),
                effects,
            )
            assertEquals(ArbiterState.RailOwned(1), state)
        }
    }

    @Test
    fun aSlantedMoveThatIsNotMostlyVerticalIsJudgedAsOnAnyRow() {
        down()
        feed(ArbiterInput.Move(1, 70f, 675f))

        assertEquals(ArbiterState.ListOwned(1), state)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun aSecondFingerChangesNothing() {
        down()
        val before = state
        feed(
            ArbiterInput.Down(2, 1000f, 700f, TouchTarget.Rail),
            ArbiterInput.Move(2, 1000f, 900f),
            ArbiterInput.Up(2),
        )

        assertEquals(before, state)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun aTouchTheSystemTakesLeavesNothingBehind() {
        down()
        feed(ArbiterInput.Move(1, 55f, 702f), ArbiterInput.Cancel)

        assertEquals(ArbiterState.Idle, state)
        assertTrue(effects.isEmpty())
    }
}
