package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TouchArbiterTest {
    private val config = ArbiterConfig(slop = 10f, swipeArmDistance = 100f, thumbSide = ThumbSide.Right)
    private val row = TouchTarget.Row("row")

    private class Run(private val config: ArbiterConfig) {
        var state: ArbiterState = ArbiterState.Idle
        val effects = mutableListOf<ArbiterEffect>()

        fun feed(input: ArbiterInput) = apply {
            val transition = TouchArbiter.reduce(state, input, config)
            state = transition.state
            effects += transition.effects
        }

        fun down(target: TouchTarget, x: Float = 500f, y: Float = 500f, pointer: Long = 1) =
            feed(ArbiterInput.Down(pointer, x, y, target))

        fun move(x: Float, y: Float, pointer: Long = 1) = feed(ArbiterInput.Move(pointer, x, y))

        fun up(pointer: Long = 1) = feed(ArbiterInput.Up(pointer))

        fun clearEffects() = apply { effects.clear() }
    }

    private fun run() = Run(config)

    @Test
    fun aTouchInTheStripIsOwnedByTheRailAtOnce() {
        val run = run().down(TouchTarget.Rail, x = 1000f, y = 700f)

        assertEquals(ArbiterState.RailOwned(1), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.RailDown(1000f, 700f)), run.effects)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun theRailKeepsTheTouchWhateverTheDirectionOrPlace() {
        val run = run().down(TouchTarget.Rail, x = 1000f, y = 700f)
            .move(300f, 700f)
            .move(300f, 100f)
            .move(1000f, 900f)

        assertEquals(ArbiterState.RailOwned(1), run.state)
        assertEquals(
            listOf(
                ArbiterEffect.RailDown(1000f, 700f),
                ArbiterEffect.RailMove(300f, 700f),
                ArbiterEffect.RailMove(300f, 100f),
                ArbiterEffect.RailMove(1000f, 900f),
            ),
            run.effects,
        )
    }

    @Test
    fun liftingEndsTheRailGesture() {
        val run = run().down(TouchTarget.Rail).up()

        assertEquals(ArbiterState.Idle, run.state)
        assertEquals(ArbiterEffect.RailUp, run.effects.last())
    }

    @Test
    fun aTouchOnARowStaysUndecidedWithinTheSlop() {
        val run = run().down(row).move(506f, 506f)

        assertTrue(run.state is ArbiterState.Undecided)
        assertTrue(run.effects.isEmpty())
        assertFalse(run.state.consumesTouches)
    }

    @Test
    fun liftingBeforeAnythingHappensIsATapAndEmitsNothing() {
        val run = run().down(row).up()

        assertEquals(ArbiterState.Idle, run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun verticalMovementOnARowMakesTheListTheOwner() {
        val run = run().down(row).move(500f, 540f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
        assertTrue(run.effects.isEmpty())
        assertFalse(run.state.consumesTouches)
    }

    @Test
    fun verticalMovementOnEmptySpaceMakesTheListTheOwner() {
        val run = run().down(TouchTarget.Other).move(500f, 460f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun aShallowDiagonalIsVerticalAndASteepEnoughSidewaysMoveIsHorizontal() {
        // Towards the middle with thumb side right is to the left.
        val belowBias = run().down(row).move(500f - 140f, 500f + 100f)
        val aboveBias = run().down(row).move(500f - 160f, 500f + 100f)

        assertEquals(ArbiterState.ListOwned(1), belowBias.state)
        assertTrue(aboveBias.state is ArbiterState.RowSwipe)
    }

    @Test
    fun movingTowardsTheMiddleOnARowStartsASwipeThatFollowsTheFingerAfterTheSlop() {
        val run = run().down(row).move(470f, 500f)

        assertEquals(ArbiterState.RowSwipe(1, "row", 500f, inward = 20f, armed = false), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeMoved("row", 20f)), run.effects)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun movingTowardsTheThumbEdgeOnARowHasNoOwner() {
        val run = run().down(row).move(540f, 500f)

        assertEquals(ArbiterState.Unowned(1), run.state)
        assertTrue(run.effects.isEmpty())
        assertFalse(run.state.consumesTouches)
    }

    @Test
    fun sidewaysMovementOnEmptySpaceHasNoOwner() {
        val run = run().down(TouchTarget.Other).move(400f, 500f)

        assertEquals(ArbiterState.Unowned(1), run.state)
    }

    @Test
    fun withTheThumbOnTheLeftTheMiddleIsToTheRight() {
        val left = Run(config.copy(thumbSide = ThumbSide.Left))

        left.down(row).move(540f, 500f)

        assertTrue(left.state is ArbiterState.RowSwipe)
        assertTrue(run().down(row).move(540f, 500f).state is ArbiterState.Unowned)
    }

    @Test
    fun theSwipeArmsAtTheDistanceAndDisarmsWhenPulledBack() {
        val run = run().down(row).move(470f, 500f).clearEffects()

        run.move(500f - 109f, 500f)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeMoved("row", 99f)), run.effects)

        run.clearEffects().move(500f - 110f, 500f)
        assertEquals(
            listOf(ArbiterEffect.SwipeMoved("row", 100f), ArbiterEffect.SwipeArmed("row")),
            run.effects,
        )

        run.clearEffects().move(500f - 50f, 500f)
        assertEquals(
            listOf(ArbiterEffect.SwipeMoved("row", 40f), ArbiterEffect.SwipeDisarmed("row")),
            run.effects,
        )
    }

    @Test
    fun aVerticalWobbleDuringASwipeDoesNotChangeTheOwner() {
        val run = run().down(row).move(470f, 500f).move(470f, 900f)

        assertTrue(run.state is ArbiterState.RowSwipe)
    }

    @Test
    fun liftingAnArmedSwipeCommitsAndADisarmedOneCancels() {
        val armed = run().down(row).move(380f, 500f).clearEffects().up()
        val short = run().down(row).move(450f, 500f).clearEffects().up()

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeCommitted("row")), armed.effects)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeCancelled("row")), short.effects)
        assertEquals(ArbiterState.Idle, armed.state)
        assertEquals(ArbiterState.Idle, short.state)
    }

    @Test
    fun theLongPressTimeOnARowAsksForTheSheetOnceAndNeverScrolls() {
        val run = run().down(row).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.RowLongPress(1), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.LongPressed("row")), run.effects)

        run.clearEffects().move(500f, 900f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.RowLongPress(1), run.state)
        assertTrue(run.effects.isEmpty())
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun theLongPressTimeAfterTheOwnerIsDecidedChangesNothing() {
        val run = run().down(row).move(500f, 600f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun aLongPressOnEmptySpaceHasNoOwnerHere() {
        val run = run().down(TouchTarget.Other).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.Unowned(1), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun aSystemCancelEndsEveryOwnerWithoutACommit() {
        val rail = run().down(TouchTarget.Rail).clearEffects().feed(ArbiterInput.Cancel)
        val swipe = run().down(row).move(300f, 500f).clearEffects().feed(ArbiterInput.Cancel)
        val list = run().down(row).move(500f, 600f).clearEffects().feed(ArbiterInput.Cancel)
        val longPress = run().down(row).feed(ArbiterInput.LongPressElapsed).clearEffects().feed(ArbiterInput.Cancel)
        val undecided = run().down(row).feed(ArbiterInput.Cancel)

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.RailCancel), rail.effects)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeCancelled("row")), swipe.effects)
        assertTrue(list.effects.isEmpty())
        assertTrue(longPress.effects.isEmpty())
        assertTrue(undecided.effects.isEmpty())
        listOf(rail, swipe, list, longPress, undecided).forEach { assertEquals(ArbiterState.Idle, it.state) }
    }

    @Test
    fun aSecondFingerIsIgnored() {
        val run = run().down(TouchTarget.Rail, pointer = 1).clearEffects()
            .down(row, pointer = 2)
            .move(100f, 100f, pointer = 2)
            .up(pointer = 2)

        assertEquals(ArbiterState.RailOwned(1), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun theFirstFingerLiftingEndsTheGestureAndTheRestOfTheOtherFingerIsIgnored() {
        val run = run().down(row, pointer = 1).down(row, pointer = 2).up(pointer = 1)
            .move(100f, 900f, pointer = 2)
            .up(pointer = 2)

        assertEquals(ArbiterState.Idle, run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun aNewTouchStartsCleanAfterTheLastOne() {
        val run = run().down(row).move(380f, 500f).up().down(TouchTarget.Rail, pointer = 3)

        assertEquals(ArbiterState.RailOwned(3), run.state)
    }

    @Test
    fun movesAndLiftsWithNoTouchDownAreIgnored() {
        val run = run().move(1f, 1f).up().feed(ArbiterInput.LongPressElapsed).feed(ArbiterInput.Cancel)

        assertEquals(ArbiterState.Idle, run.state)
        assertTrue(run.effects.isEmpty())
    }
}
