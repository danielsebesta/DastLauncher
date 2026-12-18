package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Test

class GestureMathTest {
    @Test
    fun `a rightward row swipe is toward a right thumb and away from a left thumb`() {
        assertEquals(ConfigurableGesture.RowSwipeTowardThumb, rowGestureFor(dx = 48f, thumbSide = ThumbSide.Right))
        assertEquals(ConfigurableGesture.RowSwipeTowardOther, rowGestureFor(dx = 48f, thumbSide = ThumbSide.Left))
    }

    @Test
    fun `a leftward row swipe is toward a left thumb and away from a right thumb`() {
        assertEquals(ConfigurableGesture.RowSwipeTowardThumb, rowGestureFor(dx = -48f, thumbSide = ThumbSide.Left))
        assertEquals(ConfigurableGesture.RowSwipeTowardOther, rowGestureFor(dx = -48f, thumbSide = ThumbSide.Right))
    }

    @Test
    fun `only the direction decides, not the distance travelled`() {
        for (side in ThumbSide.entries) {
            val toward = rowGestureFor(dx = side.edgeSign * 0.5f, thumbSide = side)
            val farToward = rowGestureFor(dx = side.edgeSign * 480f, thumbSide = side)
            val away = rowGestureFor(dx = side.inwardSign * 0.5f, thumbSide = side)
            assertEquals(ConfigurableGesture.RowSwipeTowardThumb, toward)
            assertEquals(toward, farToward)
            assertEquals(ConfigurableGesture.RowSwipeTowardOther, away)
        }
    }

    @Test
    fun `a row swipe with no horizontal travel is never toward the thumb`() {
        for (side in ThumbSide.entries) {
            assertEquals(ConfigurableGesture.RowSwipeTowardOther, rowGestureFor(dx = 0f, thumbSide = side))
        }
    }
}
