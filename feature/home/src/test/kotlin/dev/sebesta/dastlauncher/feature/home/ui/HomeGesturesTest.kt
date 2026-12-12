package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.geometry.Offset
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailGeometry
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeGesturesTest {
    private val scope = TestScope()
    private val ticks = mutableListOf<TickStrength>()
    private val events = mutableListOf<HomeEvent>()

    private val layout = RailLayout.compute(
        windowWidth = 1080f,
        usableHeight = 1800f,
        columnBottom = 1900f,
        entryCount = 5,
        stripWidth = 144f,
        minPitch = 42f,
        maxPitch = 78f,
        thumbSide = ThumbSide.Right,
    )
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
        bounds = RowBoundsRegistry(),
        swipe = RowSwipeState(scope),
        haptics = { ticks += it },
    ).apply {
        onEvent = { events += it }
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
}
