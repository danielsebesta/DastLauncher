package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailStateMachineTest {
    // Ten slots of 20 px starting at y = 100: slot n spans 100 + 20n until 120 + 20n.
    private val geometry = RailGeometry(top = 100f, pitch = 20f, count = 10)
    private val strengths = List(10) { index ->
        if (index == 0 || index == 9) TickStrength.Boundary else TickStrength.Letter
    }
    private val config = RailConfig(
        geometry = geometry,
        tickStrengths = strengths,
        ticksEnabled = true,
        chooseEnabled = false,
        chooseEngageDistance = 72f,
        chooseDisengageDistance = 48f,
    )

    private class Run(private val config: RailConfig) {
        var state: RailState = RailState.Idle
        val effects = mutableListOf<RailEffect>()

        fun feed(input: RailInput) = apply {
            val transition = RailStateMachine.reduce(state, input, config)
            state = transition.state
            effects += transition.effects
        }

        fun down(y: Float, inward: Float = 0f) = feed(RailInput.Down(y, inward))

        fun move(y: Float, inward: Float = 0f) = feed(RailInput.Move(y, inward))

        fun clearEffects() = apply { effects.clear() }
    }

    private fun run(config: RailConfig = this.config) = Run(config)

    private val selectedTick = { index: Int, strength: TickStrength ->
        listOf(RailEffect.Selected(index), RailEffect.Tick(strength))
    }

    @Test
    fun touchDownSelectsTheSlotUnderTheFingerWithOneTick() {
        val run = run().down(y = 150f)

        assertEquals(RailState.Scrubbing(selected = 2, choosing = false), run.state)
        assertEquals(selectedTick(2, TickStrength.Letter), run.effects)
    }

    @Test
    fun touchDownAboveAndBelowTheRailSelectsTheEnds() {
        assertEquals(0, (run().down(y = 10f).state as RailState.Scrubbing).selected)
        assertEquals(9, (run().down(y = 5000f).state as RailState.Scrubbing).selected)
    }

    @Test
    fun movingWithinASlotEmitsNothing() {
        val run = run().down(y = 150f).clearEffects().move(141f).move(159f)

        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun crossingABoundaryByLessThanTheHysteresisKeepsTheSelection() {
        // Slot 2 ends at y = 160. 20 % of 20 px is 4 px.
        val run = run().down(y = 150f).clearEffects().move(163f)

        assertEquals(2, (run.state as RailState.Scrubbing).selected)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun crossingABoundaryByMoreThanTheHysteresisChangesTheSelectionOnceWithATick() {
        val run = run().down(y = 150f).clearEffects().move(165f)

        assertEquals(3, (run.state as RailState.Scrubbing).selected)
        assertEquals(selectedTick(3, TickStrength.Letter), run.effects)
    }

    @Test
    fun theSelectionAlsoChangesWhenMovingUpPastTheHysteresis() {
        val stays = run().down(y = 150f).clearEffects().move(137f)
        val moves = run().down(y = 150f).clearEffects().move(135f)

        assertEquals(2, (stays.state as RailState.Scrubbing).selected)
        assertEquals(1, (moves.state as RailState.Scrubbing).selected)
        assertEquals(selectedTick(1, TickStrength.Letter), moves.effects)
    }

    @Test
    fun aJumpOverSeveralSlotsChangesTheSelectionOnce() {
        val run = run().down(y = 110f).clearEffects().move(290f)

        assertEquals(selectedTick(9, TickStrength.Boundary), run.effects)
    }

    @Test
    fun beyondTheEndsTheSelectionStaysOnTheEndSlot() {
        val top = run().down(y = 105f).clearEffects().move(-500f)
        val bottom = run().down(y = 295f).clearEffects().move(9000f)

        assertTrue(top.effects.isEmpty())
        assertTrue(bottom.effects.isEmpty())
        assertEquals(0, (top.state as RailState.Scrubbing).selected)
        assertEquals(9, (bottom.state as RailState.Scrubbing).selected)
    }

    @Test
    fun theEndsTickHarderThanTheLettersBetween() {
        assertEquals(RailEffect.Tick(TickStrength.Boundary), run().down(y = 101f).effects.last())
        assertEquals(RailEffect.Tick(TickStrength.Letter), run().down(y = 201f).effects.last())
        assertEquals(RailEffect.Tick(TickStrength.Boundary), run().down(y = 299f).effects.last())
    }

    @Test
    fun withTicksOffSelectionStillChangesButNothingTicks() {
        val run = run(config.copy(ticksEnabled = false)).down(y = 150f).move(250f)

        assertEquals(listOf<RailEffect>(RailEffect.Selected(2), RailEffect.Selected(7)), run.effects)
    }

    @Test
    fun liftingReleasesTheSelectedSlot() {
        val run = run().down(y = 150f).clearEffects().feed(RailInput.Up)

        assertEquals(RailState.Idle, run.state)
        assertEquals(listOf<RailEffect>(RailEffect.Released(2, launchHighlighted = false)), run.effects)
    }

    @Test
    fun cancelReportsACancelAndNeverARelease() {
        val run = run().down(y = 150f).clearEffects().feed(RailInput.Cancel)

        assertEquals(RailState.Idle, run.state)
        assertEquals(listOf<RailEffect>(RailEffect.Cancelled), run.effects)
    }

    @Test
    fun aSecondTouchDownWhileScrubbingChangesNothing() {
        val run = run().down(y = 150f).clearEffects().down(y = 250f)

        assertEquals(RailState.Scrubbing(2, false), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun inputWithNoTouchDownIsIgnored() {
        val run = run().move(150f).feed(RailInput.Up).feed(RailInput.Cancel)

        assertEquals(RailState.Idle, run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun anEmptyRailSelectsNothing() {
        val empty = config.copy(geometry = geometry.copy(count = 0), tickStrengths = emptyList())

        assertEquals(RailState.Idle, run(empty).down(y = 150f).state)
    }

    @Test
    fun withTheOptionOffMovingInwardNeverStartsChoosing() {
        val run = run().down(y = 150f).move(150f, inward = 500f)

        assertEquals(RailState.Scrubbing(2, choosing = false), run.state)
    }

    @Test
    fun choosingStartsAtTheEngageDistanceAndStopsBelowTheDisengageDistance() {
        val choose = config.copy(chooseEnabled = true)
        val run = run(choose).down(y = 150f).clearEffects()

        run.move(150f, inward = 71f)
        assertEquals(false, (run.state as RailState.Scrubbing).choosing)

        run.move(150f, inward = 72f)
        assertEquals(listOf<RailEffect>(RailEffect.ChoosingChanged(true)), run.effects)

        run.clearEffects().move(150f, inward = 60f)
        assertTrue(run.effects.isEmpty())
        assertEquals(true, (run.state as RailState.Scrubbing).choosing)

        run.move(150f, inward = 48f)
        assertEquals(true, (run.state as RailState.Scrubbing).choosing)

        run.clearEffects().move(150f, inward = 47f)
        assertEquals(listOf<RailEffect>(RailEffect.ChoosingChanged(false)), run.effects)
    }

    @Test
    fun theSelectionIsFrozenWhileChoosing() {
        val choose = config.copy(chooseEnabled = true)
        val run = run(choose).down(y = 150f).move(150f, inward = 80f).clearEffects().move(250f, inward = 80f)

        assertEquals(2, (run.state as RailState.Scrubbing).selected)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun liftingWhileChoosingAsksToLaunchTheHighlightedRow() {
        val choose = config.copy(chooseEnabled = true)
        val run = run(choose).down(y = 150f).move(150f, inward = 80f).clearEffects().feed(RailInput.Up)

        assertEquals(listOf<RailEffect>(RailEffect.Released(2, launchHighlighted = true)), run.effects)
    }
}
