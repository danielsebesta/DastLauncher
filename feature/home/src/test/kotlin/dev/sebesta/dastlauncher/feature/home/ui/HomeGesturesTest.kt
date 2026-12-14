package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailGeometry
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeGesturesTest {
    private val scope = TestScope()
    private val ticks = mutableListOf<TickStrength>()
    private val events = mutableListOf<HomeEvent>()

    private val layout = RailLayout.compute(
        windowWidth = 1080f,
        railTop = 1500f,
        columnBottom = 1900f,
        entryCount = 5,
        stripWidth = 144f,
        minPitch = 42f,
        maxPitch = 78f,
        thumbSide = ThumbSide.Right,
    )
    private val column = HomeColumnState(LazyListState(), scope)
    private val bounds = RowBoundsRegistry()
    private val gestures = HomeGestures(
        controller = RailController(
            scope = scope,
            haptics = { ticks += it },
            layout = layout,
            config = RailConfig(
                geometry = RailGeometry(top = 1500f, pitch = 78f, count = 5),
                tickStrengths = List(5) { TickStrength.Letter },
                ticksEnabled = true,
                chooseEnabled = false,
                chooseEngageDistance = 216f,
                chooseDisengageDistance = 144f,
            ),
        ),
        bounds = bounds,
        swipe = RowSwipeState(scope),
        haptics = { ticks += it },
        column = column,
    ).apply {
        onEvent = { events += it }
        topLine = 600f
        usableTop = 100f
        usableBottom = 2000f
    }

    private fun swipeUpFrom(y: Float) {
        gestures.classify(Offset(400f, y))
        gestures.handle(ArbiterEffect.EmptySpaceSwipeUpArmed)
        gestures.handle(ArbiterEffect.EmptySpaceSwipeUpCommitted)
    }

    @Test
    fun anUpwardSwipeFromEmptySpaceAsksForSearchWithATickWhenArmed() {
        swipeUpFrom(y = 800f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(listOf(TickStrength.Boundary), ticks)
    }

    @Test
    fun anEmptySpaceLongPressAsksForTheHomeMenu() {
        gestures.classify(Offset(400f, 800f))
        gestures.handle(ArbiterEffect.EmptySpaceLongPressed)

        assertEquals(listOf<HomeEvent>(HomeEvent.HomeMenuRequested), events)
        assertEquals(listOf(TickStrength.Boundary), ticks)
    }

    @Test
    fun aSwipeThatStartsUnderTheStatusBarBelongsToTheSystem() {
        swipeUpFrom(y = 60f)

        assertTrue(events.isEmpty())
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun aSwipeThatStartsInTheGestureAreaBelongsToTheSystem() {
        swipeUpFrom(y = 2050f)

        assertTrue(events.isEmpty())
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun theNextTouchIsJudgedByWhereItStarts() {
        swipeUpFrom(y = 60f)
        swipeUpFrom(y = 800f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun aTouchOnARowIsTheRowWhetherItIsAFavouriteOrInTheList() {
        bounds.update(RowLayer.Favourites, "maps", Rect(0f, 600f, 900f, 700f))
        bounds.update(RowLayer.AppList, "phone", Rect(0f, 900f, 900f, 1000f))

        assertEquals(TouchTarget.Row("maps", favourite = true), gestures.classify(Offset(400f, 650f)))
        assertEquals(TouchTarget.Row("phone"), gestures.classify(Offset(400f, 950f)))
    }

    @Test
    fun aTouchAboveTheColumnIsInTheHeaderZoneAndOneInAGapOfTheColumnIsNot() {
        assertEquals(TouchTarget.Other, gestures.classify(Offset(400f, 300f)))
        assertEquals(TouchTarget.Gap, gestures.classify(Offset(400f, 800f)))
    }

    @Test
    fun aTouchInTheStripIsTheRailEvenOverARow() {
        bounds.update(RowLayer.Favourites, "maps", Rect(0f, 1500f, 1080f, 1600f))

        assertEquals(TouchTarget.Rail, gestures.classify(Offset(1000f, 1540f)))
    }

    @Test
    fun aTouchOnTheActionButtonIsTheButtonsEvenInTheStrip() {
        gestures.actionButtonBounds = Rect(850f, 1950f, 1020f, 2120f)

        assertEquals(TouchTarget.ActionButton, gestures.classify(Offset(1000f, 2000f)))
    }

    @Test
    fun touchingTheRailOpensTheListBeforeTheColumnMoves() {
        assertFalse(column.listOpen)

        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f))

        assertTrue(column.listOpen)
    }

    @Test
    fun liftingOnALetterKeepsTheListOpenAndLiftingOnTheStarClosesIt() {
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        gestures.handle(ArbiterEffect.RailUp)
        assertTrue(column.listOpen)

        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f))
        gestures.handle(ArbiterEffect.RailUp)
        assertFalse(column.listOpen)
    }

    @Test
    fun aCancelledFirstTouchLeavesTheListClosed() {
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        gestures.handle(ArbiterEffect.RailCancel)

        assertFalse(column.listOpen)
    }

    @Test
    fun touchingTheRailMovesTheColumnAndLiftingLeavesItThere() {
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f))
        assertEquals(0, column.scrubbedEntry)

        gestures.handle(ArbiterEffect.RailMove(1000f, 1540f + 78f))
        assertEquals(1, column.scrubbedEntry)

        gestures.handle(ArbiterEffect.RailUp)
        assertEquals(null, column.scrubbedEntry)
        assertEquals(1, column.lastScrubbedEntry)
    }

    @Test
    fun aCancelledScrubEndsWithoutALaunch() {
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f))
        gestures.handle(ArbiterEffect.RailCancel)

        assertEquals(null, column.scrubbedEntry)
        assertTrue(events.isEmpty())
    }

    private fun favouriteDrag() {
        bounds.update(RowLayer.Favourites, "a", Rect(0f, 600f, 900f, 700f))
        bounds.update(RowLayer.Favourites, "b", Rect(0f, 700f, 900f, 800f))
        bounds.update(RowLayer.Favourites, "c", Rect(0f, 800f, 900f, 900f))
        gestures.favouriteKeys = listOf("a", "b", "c")
        gestures.dragThreshold = 10f
    }

    @Test
    fun aFavouriteDragCommitsExactlyOneReorderOnLift() {
        favouriteDrag()

        gestures.handle(ArbiterEffect.DragArmed("a"))
        gestures.handle(ArbiterEffect.DragMoved("a", 60f))
        gestures.handle(ArbiterEffect.DragMoved("a", 120f))
        gestures.handle(ArbiterEffect.DragCommitted("a", 120f))
        // A repeated commit effect sees no armed machine and writes nothing more.
        gestures.handle(ArbiterEffect.DragCommitted("a", 120f))

        assertEquals(listOf<HomeEvent>(HomeEvent.Reorder(0, 1)), events)
        assertFalse(gestures.drag.armed)
    }

    @Test
    fun aCancelledFavouriteDragWritesNothingAndRestoresTheOrder() {
        favouriteDrag()

        gestures.handle(ArbiterEffect.DragArmed("a"))
        gestures.handle(ArbiterEffect.DragMoved("a", 250f))
        gestures.handle(ArbiterEffect.DragCancelled("a"))

        assertTrue(events.isEmpty())
        assertFalse(gestures.drag.armed)
    }

    @Test
    fun aFavouriteHoldOpensTheOptionsOnLiftAndDropsTheArm() {
        favouriteDrag()
        val app = dev.sebesta.dastlauncher.feature.home.data.PreviewData.entry("Maps", "M")
        gestures.appsById = mapOf(rowId(app.id) to app)
        bounds.update(RowLayer.Favourites, rowId(app.id), Rect(0f, 600f, 900f, 700f))
        gestures.favouriteKeys = listOf(rowId(app.id))

        gestures.handle(ArbiterEffect.DragArmed(rowId(app.id)))
        gestures.handle(ArbiterEffect.LongPressed(rowId(app.id)))

        assertEquals(listOf<HomeEvent>(HomeEvent.AppOptionsRequested(app)), events)
        assertFalse(gestures.drag.armed)
    }
}
