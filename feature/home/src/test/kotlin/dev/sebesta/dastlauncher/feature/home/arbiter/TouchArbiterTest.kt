package dev.sebesta.dastlauncher.feature.home.arbiter

import dev.sebesta.dastlauncher.core.model.ThumbSide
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

        val gestureEffects: List<ArbiterEffect>
            get() = effects.filterNot { it is ArbiterEffect.EmptySpaceSwipePulled }

        val pulls: List<Float>
            get() = effects.filterIsInstance<ArbiterEffect.EmptySpaceSwipePulled>().map { it.distance }
    }

    private fun run() = Run(config)

    private val searchConfig = config.copy(atRest = true)

    private fun searchRun() = Run(searchConfig)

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
    fun verticalMovementInAGapOfTheColumnMakesTheColumnTheOwner() {
        val run = run().down(TouchTarget.Gap).move(500f, 460f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun verticalMovementOnBareWallpaperInTheHeaderZoneHasNoOwnerHere() {
        val run = run().down(TouchTarget.Other).move(500f, 460f)

        assertEquals(ArbiterState.Unowned(1), run.state)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun downwardMovementWithTheColumnAtRestIsTheSwipeDownBecauseThereIsNothingToScroll() {
        listOf(row, TouchTarget.Gap).forEach { target ->
            val run = searchRun().down(target).move(500f, 540f)

            assertEquals(ArbiterState.EmptySpaceSwipe(1, 500f, armed = false, downward = true), run.state)
        }
    }

    @Test
    fun downwardMovementWithTheColumnScrolledAwayScrollsIt() {
        listOf(row, TouchTarget.Gap).forEach { target ->
            val run = run().down(target).move(500f, 540f)

            assertEquals(ArbiterState.ListOwned(1), run.state)
        }
    }

    @Test
    fun sidewaysMovementOnACardStaysTheCardsOwn() {
        val run = run().down(TouchTarget.Card).move(560f, 500f)

        assertEquals(ArbiterState.ButtonOwned(1), run.state)
        assertFalse(run.state.consumesTouches)
    }

    @Test
    fun aLongPressOnACardIsNotTheHomeMenu() {
        val run = searchRun().down(TouchTarget.Card).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.ButtonOwned(1), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun verticalMovementOnACardStillScrollsTheColumn() {
        val run = run().down(TouchTarget.Card).move(500f, 460f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun aDragOnAnOpenWidgetEditorIsTheEditorsWhicheverWayItGoes() {
        val down = searchRun().down(TouchTarget.Editor).move(500f, 900f).up()
        val up = run().down(TouchTarget.Editor).move(500f, 100f)
        val held = searchRun().down(TouchTarget.Editor).feed(ArbiterInput.LongPressElapsed)

        assertTrue(down.effects.isEmpty())
        assertEquals(ArbiterState.ButtonOwned(1), up.state)
        assertEquals(ArbiterState.ButtonOwned(1), held.state)
        assertTrue(held.effects.isEmpty())
    }

    @Test
    fun sidewaysMovementInAGapHasNoOwner() {
        val run = run().down(TouchTarget.Gap).move(560f, 500f)

        assertEquals(ArbiterState.Unowned(1), run.state)
    }

    @Test
    fun theDefaultsAreTheNumbersOfTheSpec() {
        val defaults = ArbiterConfig(slop = 10f, swipeArmDistance = 100f, thumbSide = ThumbSide.Right)

        assertEquals(1.5f, defaults.horizontalBias, 0f)
        assertEquals(72, ArbiterConfig.DEFAULT_ARM_DISTANCE_DP)
    }

    @Test
    fun aShallowDiagonalIsVerticalAndASteepEnoughSidewaysMoveIsHorizontal() {
        val belowBias = run().down(row).move(500f + 140f, 500f + 100f)
        val aboveBias = run().down(row).move(500f + 160f, 500f + 100f)

        assertEquals(ArbiterState.ListOwned(1), belowBias.state)
        assertTrue(aboveBias.state is ArbiterState.RowSwipe)
    }

    @Test
    fun movingTowardsTheThumbEdgeOnARowStartsASwipeThatFollowsTheFingerAfterTheSlop() {
        val run = run().down(row).move(530f, 500f)

        assertEquals(ArbiterState.RowSwipe(1, "row", 500f, pull = 20f, armed = false), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeMoved("row", 20f)), run.effects)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun movingTowardsTheMiddleOnARowHasNoOwnerWhenThatSideIsBoundToNothing() {
        val run = Run(config.copy(rowSwipeTowardOther = false)).down(row).move(460f, 500f)

        assertEquals(ArbiterState.Unowned(1), run.state)
        assertTrue(run.effects.isEmpty())
        assertTrue("a drag that nobody owns must not end as a tap", run.state.consumesTouches)
    }

    @Test
    fun sidewaysMovementOnEmptySpaceHasNoOwner() {
        val run = run().down(TouchTarget.Other).move(400f, 500f)

        assertEquals(ArbiterState.Unowned(1), run.state)
    }

    @Test
    fun withTheThumbOnTheLeftTheThumbEdgeIsToTheLeft() {
        val thumbOnly = config.copy(rowSwipeTowardOther = false)
        val left = Run(thumbOnly.copy(thumbSide = ThumbSide.Left))

        left.down(row).move(460f, 500f)

        assertEquals(true, (left.state as ArbiterState.RowSwipe).towardThumb)
        assertTrue(Run(thumbOnly).down(row).move(460f, 500f).state is ArbiterState.Unowned)
        assertTrue(
            Run(thumbOnly.copy(thumbSide = ThumbSide.Left)).down(row).move(540f, 500f).state is ArbiterState.Unowned,
        )
    }

    @Test
    fun theThumbSideIsPhysicalSoTheLeftSwipeArmsAtTheSameDistance() {
        val left = Run(config.copy(thumbSide = ThumbSide.Left)).down(row).move(470f, 500f).clearEffects()

        left.move(500f - 110f, 500f)

        assertEquals(
            listOf(ArbiterEffect.SwipeMoved("row", 100f), ArbiterEffect.SwipeArmed("row")),
            left.effects,
        )
    }

    @Test
    fun theSwipeArmsAtTheDistanceAndDisarmsWhenPulledBack() {
        val run = run().down(row).move(530f, 500f).clearEffects()

        run.move(500f + 109f, 500f)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeMoved("row", 99f)), run.effects)

        run.clearEffects().move(500f + 110f, 500f)
        assertEquals(
            listOf(ArbiterEffect.SwipeMoved("row", 100f), ArbiterEffect.SwipeArmed("row")),
            run.effects,
        )

        run.clearEffects().move(500f + 50f, 500f)
        assertEquals(
            listOf(ArbiterEffect.SwipeMoved("row", 40f), ArbiterEffect.SwipeDisarmed("row")),
            run.effects,
        )
    }

    @Test
    fun aVerticalWobbleDuringASwipeDoesNotChangeTheOwner() {
        val run = run().down(row).move(530f, 500f).move(530f, 900f)

        assertTrue(run.state is ArbiterState.RowSwipe)
    }

    @Test
    fun liftingAnArmedSwipeCommitsAndADisarmedOneCancels() {
        val armed = run().down(row).move(620f, 500f).clearEffects().up()
        val short = run().down(row).move(550f, 500f).clearEffects().up()

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeCommitted("row")), armed.effects)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.SwipeCancelled("row")), short.effects)
        assertEquals(ArbiterState.Idle, armed.state)
        assertEquals(ArbiterState.Idle, short.state)
    }

    @Test
    fun anUpwardSwipeOnEmptySpaceIsOwnedByHomeAndHiddenFromTheRest() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 450f)

        assertEquals(ArbiterState.EmptySpaceSwipe(1, 500f, armed = false), run.state)
        assertTrue(run.gestureEffects.isEmpty())
        assertEquals(listOf(-50f), run.pulls)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun theUpwardSwipeArmsAtTheDistanceAndALiftThenAsksForSearch() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 450f).clearEffects()

        run.move(500f, 500f - 99f)
        assertTrue(run.gestureEffects.isEmpty())
        assertEquals(listOf(-99f), run.pulls)

        run.move(500f, 500f - 100f)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceSwipeUpArmed), run.gestureEffects)

        run.clearEffects().up()
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceSwipeUpCommitted), run.effects)
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun anUpwardSwipeThatFallsBackBelowTheDistanceAsksForNothing() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 380f).move(500f, 450f).clearEffects().up()

        assertTrue(run.effects.isEmpty())
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aShortUpwardSwipeAsksForNothing() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 430f).clearEffects().up()

        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun theUpwardSwipeNeedsMoreThanTwiceTheSidewaysTravel() {
        val steep = searchRun().down(TouchTarget.Other).move(500f + 40f, 500f - 81f)
        val shallow = searchRun().down(TouchTarget.Other).move(500f + 40f, 500f - 79f)

        assertTrue(steep.state is ArbiterState.EmptySpaceSwipe)
        assertEquals(ArbiterState.Unowned(1), shallow.state)
    }

    @Test
    fun aDownwardSwipeAtRestOnEmptySpaceIsOwnedByHomeAsASwipeDown() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 600f)

        assertEquals(ArbiterState.EmptySpaceSwipe(1, 500f, armed = true, downward = true), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceSwipeDownArmed), run.gestureEffects)
        assertEquals(listOf(100f), run.pulls)
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun aDownwardSwipeAtRestOnARowAsksForTheShadeOnRelease() {
        val run = searchRun().down(row).move(500f, 550f).clearEffects()

        run.move(500f, 500f + 100f)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceSwipeDownArmed), run.gestureEffects)

        run.clearEffects().up()
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceSwipeDownCommitted), run.effects)
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aDownwardSwipeThatFallsBackBelowTheDistanceAsksForNothing() {
        val run = searchRun().down(row).move(500f, 620f).move(500f, 550f).clearEffects().up()

        assertTrue(run.effects.isEmpty())
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aDownwardSwipeWhileTheColumnIsScrolledAwayScrollsInstead() {
        val run = run().down(row).move(500f, 600f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun aDownwardSwipeNeedsMoreThanTwiceTheSidewaysTravel() {
        val steep = searchRun().down(TouchTarget.Other).move(500f + 40f, 500f + 81f)
        val shallow = searchRun().down(TouchTarget.Other).move(500f + 40f, 500f + 79f)

        assertTrue(steep.state is ArbiterState.EmptySpaceSwipe)
        assertEquals(ArbiterState.Unowned(1), shallow.state)
    }

    @Test
    fun atRestAnUpwardSwipeOnARowOrInAGapIsTheSearchSwipeToo() {
        val onRow = searchRun().down(row).move(500f, 380f).up()
        val inGap = searchRun().down(TouchTarget.Gap).move(500f, 380f).up()

        assertTrue(ArbiterEffect.EmptySpaceSwipeUpCommitted in onRow.effects)
        assertTrue(ArbiterEffect.EmptySpaceSwipeUpCommitted in inGap.effects)
    }

    @Test
    fun favouritesThatOverflowTheScreenStillScrollOnAnUpwardSwipe() {
        val run = Run(searchConfig.copy(searchFromColumn = false)).down(row).move(500f, 400f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun favouritesScrolledToTheirEndOpenSearchOnAFurtherUpwardSwipe() {
        val atEnd = config.copy(atRest = false, listClosed = true, searchFromColumn = true)
        val onRow = Run(atEnd).down(row).move(500f, 380f).up()
        val inGap = Run(atEnd).down(TouchTarget.Gap).move(500f, 380f).up()

        assertTrue(ArbiterEffect.EmptySpaceSwipeUpCommitted in onRow.effects)
        assertTrue(ArbiterEffect.EmptySpaceSwipeUpCommitted in inGap.effects)
    }

    @Test
    fun favouritesScrolledAwayFromRestStillScrollDownOnADownwardSwipe() {
        val atEnd = config.copy(atRest = false, listClosed = true, searchFromColumn = true)
        val run = Run(atEnd).down(row).move(500f, 620f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun favouritesNotYetAtTheirEndKeepScrollingOnAnUpwardSwipe() {
        val midway = config.copy(atRest = false, listClosed = true, searchFromColumn = false)
        val run = Run(midway).down(row).move(500f, 400f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun withTheListOpenAnUpwardSwipeOnARowScrollsTheList() {
        val run = run().down(row).move(500f, 400f)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun theActionButtonKeepsItsTouchesWhateverTheyDo() {
        val run = searchRun().down(TouchTarget.ActionButton).move(500f, 300f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.ButtonOwned(1), run.state)
        assertFalse(run.state.consumesTouches)
        assertTrue(run.effects.isEmpty())
        assertEquals(ArbiterState.Idle, run.up().state)
    }

    @Test
    fun withTheColumnScrolledAwayAnUpwardSwipeOnEmptySpaceIsNotTheSearchSwipe() {
        val run = run().down(TouchTarget.Other).move(500f, 400f)

        assertEquals(ArbiterState.Unowned(1), run.state)
    }

    @Test
    fun aSystemCancelEndsTheUpwardSwipeWithoutAsking() {
        val run = searchRun().down(TouchTarget.Other).move(500f, 300f).clearEffects().feed(ArbiterInput.Cancel)

        assertTrue(run.effects.isEmpty())
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun theLongPressTimeOnARowAsksForTheSheetOnceAndNeverScrolls() {
        val run = run().down(row).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.RowLongPress(1, "row", 500f, 500f), run.state)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.LongPressed("row")), run.effects)

        run.clearEffects().move(500f, 900f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.RowLongPress(1, "row", 500f, 500f), run.state)
        assertTrue(run.effects.isEmpty())
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun theLongPressTimeOnAFavouriteRowOpensTheSheetAndArmsADrag() {
        val run = run().down(TouchTarget.Row("row", favourite = true)).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.RowLongPress(1, "row", 500f, 500f, favourite = true), run.state)
        assertEquals(
            listOf<ArbiterEffect>(ArbiterEffect.LongPressed("row"), ArbiterEffect.DragArmed("row")),
            run.effects,
        )
        assertTrue(run.state.consumesTouches)
    }

    @Test
    fun aFavouriteHoldThatNeverDragsDisarmsOnLiftWithoutRequestingTheSheetAgain() {
        val run = run().down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .move(503f, 508f)
            .clearEffects()
            .up()

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragCancelled("row")), run.effects)
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aFavouriteDragFollowsTheFingerAndCommitsOnceOnLift() {
        val run = run().down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .clearEffects()

        run.move(500f, 560f)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragMoved("row", 60f)), run.effects)

        run.clearEffects().move(500f, 620f).clearEffects().up()

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragCommitted("row", 120f)), run.effects)
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aSidewaysMoveAfterArmingDoesNotStartAFavouriteDrag() {
        val run = run().down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .clearEffects()

        run.move(700f, 500f)

        assertTrue(run.effects.isEmpty())
        assertEquals(ArbiterState.RowLongPress(1, "row", 500f, 500f, favourite = true), run.state)

        run.clearEffects().up()
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragCancelled("row")), run.effects)
    }

    @Test
    fun aSystemCancelOfAFavouriteDragCancelsWithoutACommit() {
        val run = run().down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .move(500f, 600f)
            .clearEffects()
            .feed(ArbiterInput.Cancel)

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragCancelled("row")), run.effects)
        assertEquals(ArbiterState.Idle, run.state)
    }

    @Test
    fun aVerticalFavouriteDragWorksWithEitherThumbSide() {
        val right = run().down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .clearEffects()
            .move(500f, 580f)
        val left = Run(config.copy(thumbSide = ThumbSide.Left))
            .down(TouchTarget.Row("row", favourite = true))
            .feed(ArbiterInput.LongPressElapsed)
            .clearEffects()
            .move(500f, 580f)

        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.DragMoved("row", 80f)), right.effects)
        assertEquals(right.effects, left.effects)
        assertEquals(right.state, left.state)
    }

    @Test
    fun theLongPressTimeAfterTheOwnerIsDecidedChangesNothing() {
        val run = run().down(row).move(500f, 600f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.ListOwned(1), run.state)
    }

    @Test
    fun aLongPressOnTheRailAsksForNothing() {
        val run = run().down(TouchTarget.Rail).clearEffects().feed(ArbiterInput.LongPressElapsed)

        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun aLongPressOnEmptySpaceRequestsTheHomeMenuWhileHomeIsAtRest() {
        val header = searchRun().down(TouchTarget.Other).feed(ArbiterInput.LongPressElapsed)
        val gap = searchRun().down(TouchTarget.Gap).feed(ArbiterInput.LongPressElapsed)

        listOf(header, gap).forEach {
            assertEquals(ArbiterState.Unowned(1), it.state)
            assertEquals(listOf<ArbiterEffect>(ArbiterEffect.EmptySpaceLongPressed), it.effects)
        }
    }

    @Test
    fun aLongPressOnTheGlanceHeaderAsksForNothingSoTheHeaderCanOpenItsSheet() {
        val run = searchRun().down(TouchTarget.Header).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.ButtonOwned(1), run.state)
        assertTrue(run.effects.isEmpty())
        assertFalse(run.state.consumesTouches)
    }

    @Test
    fun aLongPressOnEmptySpaceAsksForNothingWhileTheColumnIsScrolled() {
        val run = run().down(TouchTarget.Other).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.Unowned(1), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun aTouchOnTheWidgetStaysWithTheWidgetWhateverTheDirection() {
        val up = run().down(TouchTarget.Widget).move(500f, 300f)
        val sideways = run().down(TouchTarget.Widget).move(700f, 500f)
        val searchUp = searchRun().down(TouchTarget.Widget).move(500f, 300f)

        listOf(up, sideways, searchUp).forEach {
            assertEquals(ArbiterState.WidgetOwned(1), it.state)
            assertFalse(it.state.consumesTouches)
            assertTrue(it.effects.isEmpty())
        }
    }

    @Test
    fun aLongPressOnTheWidgetClaimsTheTouchForItsOptions() {
        val run = searchRun().down(TouchTarget.Widget).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.WidgetLongPress(1), run.state)
        assertTrue(run.state.consumesTouches)
        assertEquals(listOf<ArbiterEffect>(ArbiterEffect.WidgetLongPressed), run.effects)
    }

    @Test
    fun aTouchThatMovedOnTheWidgetIsNotALongPressAnyMore() {
        val run = run().down(TouchTarget.Widget).move(500f, 300f).feed(ArbiterInput.LongPressElapsed)

        assertEquals(ArbiterState.WidgetOwned(1), run.state)
        assertTrue(run.effects.isEmpty())
    }

    @Test
    fun liftingEndsTheWidgetTouches() {
        assertEquals(ArbiterState.Idle, run().down(TouchTarget.Widget).move(500f, 300f).up().state)
        assertEquals(
            ArbiterState.Idle,
            run().down(TouchTarget.Widget).feed(ArbiterInput.LongPressElapsed).up().state,
        )
    }

    @Test
    fun aSystemCancelEndsEveryOwnerWithoutACommit() {
        val rail = run().down(TouchTarget.Rail).clearEffects().feed(ArbiterInput.Cancel)
        val swipe = run().down(row).move(700f, 500f).clearEffects().feed(ArbiterInput.Cancel)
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
        val run = run().down(row).move(620f, 500f).up().down(TouchTarget.Rail, pointer = 3)

        assertEquals(ArbiterState.RailOwned(3), run.state)
    }

    @Test
    fun movesAndLiftsWithNoTouchDownAreIgnored() {
        val run = run().move(1f, 1f).up().feed(ArbiterInput.LongPressElapsed).feed(ArbiterInput.Cancel)

        assertEquals(ArbiterState.Idle, run.state)
        assertTrue(run.effects.isEmpty())
    }
}
