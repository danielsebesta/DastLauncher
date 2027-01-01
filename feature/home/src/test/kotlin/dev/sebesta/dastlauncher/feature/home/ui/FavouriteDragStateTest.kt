package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.snap
import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouriteDragStateTest {
    private val drag = FavouriteDragState()
    private val keys = listOf("a", "b", "c")

    private fun pickUpA() = drag.begin("a", keys, heights = List(keys.size) { 100f })

    @Test
    fun aDropEndsTheDragAtOnceAndLeavesTheRowToSettle() {
        pickUpA()
        drag.dragTo(130f)

        assertEquals("a" to "b", drag.commit())

        assertFalse(drag.armed)
        assertFalse(drag.dragging)
        assertTrue(drag.rowsMove)
        assertEquals(listOf("b", "a", "c"), drag.order(keys))
        assertEquals(30f, drag.translationOf("a"), 0f)
    }

    @Test
    fun aCancelledRowSettlesFromWhereTheFingerLeftIt() {
        pickUpA()
        drag.dragTo(130f)

        drag.cancel()

        assertEquals(keys, drag.order(keys))
        assertEquals(130f, drag.translationOf("a"), 0f)
    }

    @Test
    fun anotherDragEndsTheLanding() {
        pickUpA()
        drag.dragTo(30f)
        drag.commit()

        drag.begin("b", keys, heights = List(keys.size) { 100f })

        assertNull(drag.landing.row)
        assertEquals(0f, drag.translationOf("a"), 0f)
        assertEquals(0f, drag.translationOf("b"), 0f)
    }

    @Test
    fun theLandingEndsAtRest() = runTest {
        val frames = BroadcastFrameClock()
        pickUpA()
        drag.dragTo(30f)
        drag.commit()

        launch(UnconfinedTestDispatcher(testScheduler) + frames) { drag.landing.settle(snap()) }
        repeat(3) { frames.sendFrame(it * 16_000_000L) }

        assertFalse(drag.rowsMove)
        assertFalse(drag.isDragged("a"))
        assertEquals(0f, drag.translationOf("a"), 0f)
        assertEquals(0f, drag.liftOf("a"), 0f)
    }
}
