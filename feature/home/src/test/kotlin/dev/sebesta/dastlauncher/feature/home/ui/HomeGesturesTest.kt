package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailConfig
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailGeometry
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapConfig
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeGesturesTest {
    private val scope = TestScope()
    private val ticks = mutableListOf<TickStrength>()
    private val vibrations = mutableListOf<DastHaptic>()
    private val events = mutableListOf<HomeEvent>()
    private val wallpaperTaps = mutableListOf<Offset>()

    private val layout = RailLayout.compute(
        windowWidth = 1080f,
        top = 1500f,
        bottom = 1900f,
        entryCount = 5,
        stripWidth = 144f,
        closestPitch = 42f,
        widestPitch = 78f,
        thumbSide = ThumbSide.Right,
        look = RailLook(spacingPercent = 100),
    )
    private val column = HomeColumnState(LazyGridState(), scope)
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
        touchHaptics = { vibrations += it },
        column = column,
    ).apply {
        onEvent = { events += it }
        onWallpaperTap = { wallpaperTaps += it }
        topLine = 600f
        usableTop = 100f
        usableBottom = 2000f
    }

    private fun swipeUpFrom(y: Float) {
        gestures.classify(Offset(400f, y))
        gestures.handle(ArbiterEffect.EmptySpaceSwipePulled(-120f))
        gestures.handle(ArbiterEffect.EmptySpaceSwipeUpCommitted)
    }

    @Test
    fun theOtherEdgeReachesTheRailButWaitsWhereBackStarts() {
        gestures.controller.otherSideReach = 120f
        gestures.otherBackEdgeWidth = 60

        assertEquals(TouchTarget.RailAtBackEdge, gestures.classify(Offset(30f, 1600f)))
        assertEquals(TouchTarget.Rail, gestures.classify(Offset(90f, 1600f)))
    }

    @Test
    fun aWidgetKeepsItsTouchesInsideTheOtherEdgeReach() {
        gestures.controller.otherSideReach = 120f
        gestures.widgetSlot.bounds = Rect(48f, 1550f, 1000f, 1700f)

        assertEquals(TouchTarget.Widget, gestures.classify(Offset(90f, 1600f)))
    }

    @Test
    fun aRowInTheOtherEdgeReachIsARowUntilTheFingerSlides() {
        gestures.controller.otherSideReach = 120f
        gestures.otherBackEdgeWidth = 60
        bounds.update(RowLayer.AppList, "row") { Rect(36f, 1550f, 900f, 1700f) }
        val row = TouchTarget.RowInRailZone(TouchTarget.Row("row"))

        assertEquals(row, gestures.classify(Offset(50f, 1600f)))
        assertEquals(row, gestures.classify(Offset(90f, 1600f)))
        assertEquals(TouchTarget.Row("row"), gestures.classify(Offset(130f, 1600f)))
        assertEquals(TouchTarget.Rail, gestures.classify(Offset(90f, 1720f)))
    }

    @Test
    fun theHeaderAndTheButtonStayAheadOfARowInTheOtherEdgeReach() {
        gestures.controller.otherSideReach = 120f
        bounds.update(RowLayer.AppList, "row") { Rect(36f, 1550f, 900f, 1700f) }

        gestures.headerBounds = { Rect(0f, 1500f, 1080f, 1650f) }
        assertEquals(TouchTarget.Header, gestures.classify(Offset(90f, 1600f)))
        gestures.actionButtonBounds = Rect(0f, 1500f, 200f, 1650f)
        assertEquals(TouchTarget.ActionButton, gestures.classify(Offset(90f, 1600f)))
    }

    @Test
    fun anUpwardSwipeFromEmptySpaceAsksForSearchWithOneVibration() {
        swipeUpFrom(y = 800f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(listOf(DastHaptic.GestureThreshold), vibrations)
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun aDownwardSwipeAsksForTheShadeWithOneVibration() {
        gestures.classify(Offset(400f, 800f))
        gestures.handle(ArbiterEffect.EmptySpaceSwipePulled(120f))
        assertTrue(vibrations.isEmpty())

        gestures.handle(ArbiterEffect.EmptySpaceSwipeDownCommitted)

        assertEquals(listOf<HomeEvent>(HomeEvent.NotificationShadeRequested), events)
        assertEquals(listOf(DastHaptic.GestureThreshold), vibrations)
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun pullingHomeEitherWayWithoutCommittingNeitherVibratesNorAsksForAnything() {
        gestures.classify(Offset(400f, 800f))
        listOf(-20f, -90f, -40f, 30f, 110f, 0f).forEach { distance ->
            gestures.handle(ArbiterEffect.EmptySpaceSwipePulled(distance))
        }

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun anUpwardSwipeBoundToNothingStaysSilent() {
        gestures.swipeUpAction = GestureAction.Nothing

        swipeUpFrom(y = 800f)

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun swipeDownRunsItsBindingAndNothingWhenDisabled() {
        gestures.swipeDownAction = GestureAction.OpenSettings
        swipeDownFrom(y = 800f)
        gestures.swipeDownAction = GestureAction.Nothing
        swipeDownFrom(y = 800f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSettingsRequested), events)
    }

    @Test
    fun anEmptySpaceLongPressRunsItsBindingAndNothingWhenDisabled() {
        gestures.classify(Offset(400f, 800f))
        gestures.longPressAction = GestureAction.OpenSearch
        gestures.handle(ArbiterEffect.EmptySpaceLongPressed)
        gestures.longPressAction = GestureAction.Nothing
        gestures.handle(ArbiterEffect.EmptySpaceLongPressed)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
        assertEquals(listOf(DastHaptic.LongPress), vibrations)
    }

    private fun swipeDownFrom(y: Float) {
        gestures.classify(Offset(400f, y))
        gestures.handle(ArbiterEffect.EmptySpaceSwipePulled(120f))
        gestures.handle(ArbiterEffect.EmptySpaceSwipeDownCommitted)
    }

    @Test
    fun anEmptySpaceLongPressAsksForTheHomeMenu() {
        gestures.classify(Offset(400f, 800f))
        gestures.handle(ArbiterEffect.EmptySpaceLongPressed)

        assertEquals(listOf<HomeEvent>(HomeEvent.HomeMenuRequested), events)
        assertEquals(listOf(DastHaptic.LongPress), vibrations)
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun aSwipeThatStartsUnderTheStatusBarBelongsToTheSystem() {
        swipeUpFrom(y = 60f)

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun aSwipeThatStartsInTheGestureAreaBelongsToTheSystem() {
        swipeUpFrom(y = 2050f)

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun theNextTouchIsJudgedByWhereItStarts() {
        swipeUpFrom(y = 60f)
        swipeUpFrom(y = 800f)

        assertEquals(listOf<HomeEvent>(HomeEvent.OpenSearchRequested), events)
    }

    @Test
    fun aTouchOnARowIsTheRowWhetherItIsAFavouriteOrInTheList() {
        bounds.update(RowLayer.Favourites, "maps") { Rect(0f, 600f, 900f, 700f) }
        bounds.update(RowLayer.AppList, "phone") { Rect(0f, 900f, 900f, 1000f) }

        assertEquals(TouchTarget.Row("maps", favourite = true), gestures.classify(Offset(400f, 650f)))
        assertEquals(TouchTarget.Row("phone"), gestures.classify(Offset(400f, 950f)))
    }

    @Test
    fun anOpenWidgetEditorOwnsItsTouchesOverTheWidgetARowAndTheGapAroundThem() {
        bounds.update(RowLayer.Favourites, "maps") { Rect(0f, 1180f, 900f, 1280f) }
        gestures.widgetSlot.bounds = Rect(0f, 900f, 900f, 1100f)
        gestures.widgetSlot.editorBounds = Rect(0f, 840f, 900f, 1160f)

        assertEquals(TouchTarget.Editor, gestures.classify(Offset(450f, 860f)))
        assertEquals(TouchTarget.Editor, gestures.classify(Offset(450f, 1000f)))
        assertEquals(TouchTarget.Editor, gestures.classify(Offset(450f, 1150f)))
        assertEquals(TouchTarget.Row("maps", favourite = true), gestures.classify(Offset(450f, 1230f)))

        gestures.widgetSlot.editorBounds = null
        assertEquals(TouchTarget.Widget, gestures.classify(Offset(450f, 1000f)))
    }

    @Test
    fun aTouchAboveTheColumnIsInTheHeaderZoneAndOneInAGapOfTheColumnIsNot() {
        assertEquals(TouchTarget.Other, gestures.classify(Offset(400f, 300f)))
        assertEquals(TouchTarget.Gap, gestures.classify(Offset(400f, 800f)))
    }

    @Test
    fun aTouchOnTheGlanceHeaderIsTheHeaderNotEmptySpace() {
        gestures.headerBounds = { Rect(24f, 100f, 400f, 280f) }

        assertEquals(TouchTarget.Header, gestures.classify(Offset(120f, 180f)))
        assertEquals(TouchTarget.Other, gestures.classify(Offset(500f, 180f)))
    }

    @Test
    fun aTouchInTheStripIsTheRailEvenOverARow() {
        bounds.update(RowLayer.Favourites, "maps") { Rect(0f, 1500f, 1080f, 1600f) }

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
        bounds.update(RowLayer.Favourites, "a") { Rect(0f, 600f, 900f, 700f) }
        bounds.update(RowLayer.Favourites, "b") { Rect(0f, 700f, 900f, 800f) }
        bounds.update(RowLayer.Favourites, "c") { Rect(0f, 800f, 900f, 900f) }
        gestures.favouriteKeys = listOf("a", "b", "c")
    }

    @Test
    fun aFavouriteDragCommitsExactlyOneReorderOnLift() {
        favouriteDrag()

        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 60f)
        gestures.favouriteReorder.move("a", 60f)
        gestures.favouriteReorder.end("a")
        gestures.favouriteReorder.end("a")

        assertEquals(listOf<HomeEvent>(HomeEvent.Reorder("a", "b")), events)
        assertFalse(gestures.drag.armed)
    }

    @Test
    fun aDroppedOrderStaysUntilTheStateCatchesUp() {
        favouriteDrag()
        val stored = listOf("a", "b", "c")

        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 120f)
        gestures.favouriteReorder.end("a")

        assertEquals(listOf("b", "a", "c"), gestures.drag.order(stored))
        gestures.drag.sync(listOf("b", "a", "c"))
        assertEquals(stored, gestures.drag.order(stored))
    }

    @Test
    fun aSecondDragBeforeTheStateCatchesUpStartsFromTheOrderOnScreen() {
        favouriteDrag()

        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 120f)
        gestures.favouriteReorder.end("a")
        bounds.update(RowLayer.Favourites, "a") { Rect(0f, 700f, 900f, 800f) }
        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 120f)
        gestures.favouriteReorder.end("a")

        assertEquals(HomeEvent.Reorder("a", "c"), events.last())
        assertEquals(listOf("b", "c", "a"), gestures.drag.order(listOf("a", "b", "c")))
    }

    @Test
    fun theNonGestureMoveNamesTheRowsOnScreen() {
        favouriteDrag()

        gestures.reorder(2, 1)
        gestures.reorder(2, 3)

        assertEquals(listOf<HomeEvent>(HomeEvent.Reorder("c", "b")), events)
    }

    @Test
    fun leavingReorderModeDropsAHeldRow() {
        favouriteDrag()

        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 250f)
        gestures.favouriteReorder.reset()

        assertFalse(gestures.drag.armed)
        assertEquals(listOf("a", "b", "c"), gestures.drag.order(listOf("a", "b", "c")))
        assertTrue(events.isEmpty())
    }

    @Test
    fun aFastDragCountsEverySwappedPlace() {
        favouriteDrag()

        gestures.favouriteReorder.begin("a")

        assertEquals(2, gestures.drag.dragTo(250f))
        assertEquals(0, gestures.drag.dragTo(251f))
    }

    @Test
    fun aCancelledFavouriteDragWritesNothingAndRestoresTheOrder() {
        favouriteDrag()

        gestures.favouriteReorder.begin("a")
        gestures.favouriteReorder.move("a", 250f)
        gestures.favouriteReorder.cancel("a")

        assertTrue(events.isEmpty())
        assertFalse(gestures.drag.armed)
    }

    @Test
    fun aFavouriteLongPressOpensTheOptionsWithoutStartingAReorder() {
        favouriteDrag()
        val app = dev.sebesta.dastlauncher.feature.home.data.PreviewData.entry("Maps", "M")
        gestures.appsById = mapOf(rowId(app.id) to app)
        bounds.update(RowLayer.Favourites, rowId(app.id)) { Rect(0f, 600f, 900f, 700f) }
        gestures.favouriteKeys = listOf(rowId(app.id))

        gestures.handle(ArbiterEffect.LongPressed(rowId(app.id)))

        assertEquals(listOf<HomeEvent>(HomeEvent.AppOptionsRequested(app)), events)
        assertFalse(gestures.drag.armed)
    }

    @Test
    fun swipeUpDispatchesEachConfiguredBindingAndNothingWhenDisabled() {
        val openApp = GestureAction.OpenApp("preview.maps", "Main", BoundAppProfile.Personal)
        val cases = listOf(
            GestureAction.OpenSearch to HomeEvent.OpenSearchRequested,
            GestureAction.OpenAppList to HomeEvent.OpenAppListRequested,
            GestureAction.OpenWidgetPage to HomeEvent.AddWidgetRequested,
            GestureAction.OpenHomeMenu to HomeEvent.HomeMenuRequested,
            GestureAction.NotificationShade to HomeEvent.NotificationShadeRequested,
            GestureAction.QuickSettings to HomeEvent.QuickSettingsRequested,
            GestureAction.LockScreen to HomeEvent.LockScreenRequested,
            GestureAction.OpenSettings to HomeEvent.OpenSettingsRequested,
            openApp to HomeEvent.BoundAppRequested(openApp),
        )

        for ((action, expectedEvent) in cases) {
            events.clear()
            vibrations.clear()
            gestures.swipeUpAction = action
            swipeUpFrom(y = 800f)

            assertEquals(listOf(expectedEvent), events)
            assertEquals(listOf(DastHaptic.GestureThreshold), vibrations)
        }

        events.clear()
        vibrations.clear()
        gestures.swipeUpAction = GestureAction.Nothing
        swipeUpFrom(y = 800f)

        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
        assertTrue(ticks.isEmpty())
    }

    @Test
    fun emptySpaceDoubleTapDispatchesItsBindingAndIgnoresLateOrFarTaps() {
        gestures.doubleTapAction = GestureAction.LockScreen
        gestures.doubleTapSlop = 40f
        gestures.doubleTapTimeoutMs = 300L
        gestures.classify(Offset(400f, 300f))

        gestures.eventTimeMs = 100L
        gestures.handle(ArbiterEffect.EmptySpaceTapped(400f, 300f))
        gestures.eventTimeMs = 200L
        gestures.handle(ArbiterEffect.EmptySpaceTapped(410f, 305f))
        assertEquals(listOf<HomeEvent>(HomeEvent.LockScreenRequested), events)

        events.clear()
        gestures.eventTimeMs = 100L
        gestures.handle(ArbiterEffect.EmptySpaceTapped(400f, 300f))
        gestures.eventTimeMs = 500L
        gestures.handle(ArbiterEffect.EmptySpaceTapped(400f, 300f))
        assertTrue(events.isEmpty())

        gestures.eventTimeMs = 550L
        gestures.handle(ArbiterEffect.EmptySpaceTapped(600f, 300f))
        assertTrue(events.isEmpty())
    }

    @Test
    fun aTapOnEmptySpaceReachesTheWallpaperWithoutAnEventOrAVibration() {
        gestures.classify(Offset(400f, 300f))

        gestures.handle(ArbiterEffect.EmptySpaceTapped(400f, 300f))

        assertEquals(listOf(Offset(400f, 300f)), wallpaperTaps)
        assertTrue(events.isEmpty())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun aTapInTheSystemRegionDoesNotReachTheWallpaper() {
        gestures.classify(Offset(400f, 50f))

        gestures.handle(ArbiterEffect.EmptySpaceTapped(400f, 50f))

        assertTrue(wallpaperTaps.isEmpty())
    }

    @Test
    fun railDoubleTapLocksWhenOptedInAndRestoresListClosed() {
        gestures.railDoubleTapConfig = RailDoubleTapConfig(
            enabled = true,
            touchSlop = 10f,
            doubleTapSlop = 40f,
            doubleTapTimeoutMs = 300L,
            longPressTimeoutMs = 400L,
        )

        gestures.eventTimeMs = 100L
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        assertTrue(column.listOpen)

        gestures.eventTimeMs = 150L
        gestures.handle(ArbiterEffect.RailUp)
        gestures.eventTimeMs = 220L
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        gestures.eventTimeMs = 260L
        gestures.handle(ArbiterEffect.RailUp)

        assertEquals(listOf<HomeEvent>(HomeEvent.LockScreenRequested), events)
        assertFalse(column.listOpen)
    }

    @Test
    fun railDoubleTapDoesNothingExtraWhenNotOptedIn() {
        gestures.railDoubleTapConfig = RailDoubleTapConfig(enabled = false)

        gestures.eventTimeMs = 100L
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        gestures.eventTimeMs = 140L
        gestures.handle(ArbiterEffect.RailUp)
        gestures.eventTimeMs = 200L
        gestures.handle(ArbiterEffect.RailDown(1000f, 1540f + 78f))
        gestures.eventTimeMs = 240L
        gestures.handle(ArbiterEffect.RailUp)

        assertTrue(events.isEmpty())
        assertTrue(column.listOpen)
    }

    private val maps = PreviewData.entry("Maps", "M")

    private fun commitRowSwipe(towardThumb: Boolean) {
        gestures.appsById = mapOf(rowId(maps.id) to maps)
        bounds.update(RowLayer.Favourites, rowId(maps.id)) { Rect(0f, 600f, 900f, 700f) }
        gestures.classify(Offset(400f, 650f))
        gestures.handle(ArbiterEffect.SwipeMoved(rowId(maps.id), 110f, towardThumb))
        gestures.handle(ArbiterEffect.SwipeArmed(rowId(maps.id)))
        gestures.handle(ArbiterEffect.SwipeCommitted(rowId(maps.id), towardThumb))
    }

    @Test
    fun eachRowSwipeDirectionRunsItsOwnBinding() {
        val popup = HomeEvent.RowPopupRequested(maps, Rect(0f, 600f, 900f, 700f).toSourceBounds())
        val sheet = GestureAction.OpenAppSheet
        val info = GestureAction.OpenAppInfo
        val nothing = GestureAction.Nothing
        val cases = listOf(
            Triple(sheet, nothing, true) to popup,
            Triple(nothing, sheet, false) to popup,
            Triple(info, sheet, true) to HomeEvent.AppInfoRequested(maps),
            Triple(sheet, info, false) to HomeEvent.AppInfoRequested(maps),
            Triple(nothing, GestureAction.OpenSearch, false) to HomeEvent.OpenSearchRequested,
        )

        for ((binding, expected) in cases) {
            val (towardThumbAction, towardOtherAction, towardThumb) = binding
            events.clear()
            gestures.rowSwipeTowardThumbAction = towardThumbAction
            gestures.rowSwipeTowardOtherAction = towardOtherAction

            commitRowSwipe(towardThumb)

            assertEquals(binding.toString(), listOf(expected), events)
        }
    }

    @Test
    fun aSuggestedRowsSwipeDismissesTheSuggestionInsteadOfRunningTheBinding() {
        val suggestion = PreviewData.suggestedApps.first()
        gestures.appsById = mapOf(rowId(suggestion.id) to suggestion)
        gestures.suggestionsByKey = mapOf(rowId(suggestion.id) to suggestion)
        bounds.update(RowLayer.Favourites, rowId(suggestion.id)) { Rect(0f, 600f, 900f, 700f) }
        gestures.classify(Offset(400f, 650f))

        gestures.handle(ArbiterEffect.SwipeMoved(rowId(suggestion.id), 110f, true))
        gestures.handle(ArbiterEffect.SwipeArmed(rowId(suggestion.id)))
        gestures.handle(ArbiterEffect.SwipeCommitted(rowId(suggestion.id), true))

        assertEquals(listOf<HomeEvent>(HomeEvent.SuggestionDismissed(suggestion)), events)
    }

    @Test
    fun bothRowSwipesOpenTheRowPopupByDefaultAndNothingRunsNothing() {
        commitRowSwipe(towardThumb = true)
        commitRowSwipe(towardThumb = false)
        assertEquals(2, events.count { it is HomeEvent.RowPopupRequested })

        events.clear()
        gestures.rowSwipeTowardThumbAction = GestureAction.Nothing
        gestures.rowSwipeTowardOtherAction = GestureAction.Nothing
        commitRowSwipe(towardThumb = true)
        commitRowSwipe(towardThumb = false)
        assertTrue(events.isEmpty())
    }

    @Test
    fun theRowFollowsTheFingerTowardTheEdgeItWasSwipedToWithEitherThumbSide() {
        val key = "row"
        val expected = mapOf(
            (ThumbSide.Right to true) to 50f,
            (ThumbSide.Right to false) to -50f,
            (ThumbSide.Left to true) to -50f,
            (ThumbSide.Left to false) to 50f,
        )

        for ((case, offset) in expected) {
            gestures.thumbSide = case.first
            gestures.handle(ArbiterEffect.SwipeMoved(key, 50f, towardThumb = case.second))
            scope.testScheduler.advanceUntilIdle()

            assertEquals(case.toString(), offset, gestures.swipe.offsetOf(key), 0f)
        }
    }
}
