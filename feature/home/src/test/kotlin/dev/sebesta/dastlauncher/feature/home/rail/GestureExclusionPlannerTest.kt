package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Test

class GestureExclusionPlannerTest {
    private val strip = PxRect(left = 1000f, top = 500f, right = 1100f, bottom = 1700f)
    private val leftStrip = PxRect(left = 0f, top = 500f, right = 100f, bottom = 1700f)

    private fun plan(
        strip: PxRect = this.strip,
        thumbSide: ThumbSide = ThumbSide.Right,
        visible: Boolean = true,
        systemGestureLeftPx: Float = Float.POSITIVE_INFINITY,
        systemGestureRightPx: Float = Float.POSITIVE_INFINITY,
    ): List<PxRect> = GestureExclusionPlanner.plan(
        strip = strip,
        thumbSide = thumbSide,
        visible = visible,
        systemGestureLeftPx = systemGestureLeftPx,
        systemGestureRightPx = systemGestureRightPx,
    )

    @Test
    fun theWholeStripIsShielded() {
        assertEquals(listOf(strip), plan())
    }

    @Test
    fun theLeftThumbSideUsesTheLeftGestureInset() {
        val planned = plan(
            strip = leftStrip,
            thumbSide = ThumbSide.Left,
            systemGestureLeftPx = 48f,
            systemGestureRightPx = 0f,
        )

        assertEquals(listOf(leftStrip), planned)
    }

    @Test
    fun theRightThumbSideUsesTheRightGestureInset() {
        val planned = plan(
            thumbSide = ThumbSide.Right,
            systemGestureLeftPx = 0f,
            systemGestureRightPx = 48f,
        )

        assertEquals(listOf(strip), planned)
    }

    @Test
    fun noBandIsRequestedWhenTheThumbSideHasNoGestureInset() {
        assertEquals(
            emptyList<PxRect>(),
            plan(thumbSide = ThumbSide.Right, systemGestureLeftPx = 48f, systemGestureRightPx = 0f),
        )
        assertEquals(
            emptyList<PxRect>(),
            plan(strip = leftStrip, thumbSide = ThumbSide.Left, systemGestureLeftPx = 0f, systemGestureRightPx = 48f),
        )
    }

    @Test
    fun noBandIsRequestedForThreeButtonNavigation() {
        assertEquals(
            emptyList<PxRect>(),
            plan(thumbSide = ThumbSide.Right, systemGestureLeftPx = 0f, systemGestureRightPx = 0f),
        )
        assertEquals(
            emptyList<PxRect>(),
            plan(strip = leftStrip, thumbSide = ThumbSide.Left, systemGestureLeftPx = 0f, systemGestureRightPx = 0f),
        )
    }

    @Test
    fun noBandIsRequestedWhileTheRailIsHidden() {
        assertEquals(emptyList<PxRect>(), plan(visible = false))
    }

    @Test
    fun noBandIsRequestedForADegenerateStrip() {
        assertEquals(emptyList<PxRect>(), plan(strip = strip.copy(bottom = strip.top)))
        assertEquals(emptyList<PxRect>(), plan(strip = strip.copy(right = strip.left)))
    }
}
