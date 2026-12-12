package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GestureExclusionPlannerTest {
    private val strip = PxRect(left = 1000f, top = 500f, right = 1100f, bottom = 1700f)
    private val leftStrip = PxRect(left = 0f, top = 500f, right = 100f, bottom = 1700f)

    private fun plan(
        strip: PxRect = this.strip,
        density: Float = 2f,
        thumbSide: ThumbSide = ThumbSide.Right,
        visible: Boolean = true,
        systemGestureLeftPx: Float = Float.POSITIVE_INFINITY,
        systemGestureRightPx: Float = Float.POSITIVE_INFINITY,
    ): List<PxRect> = GestureExclusionPlanner.plan(
        strip = strip,
        density = density,
        thumbSide = thumbSide,
        visible = visible,
        systemGestureLeftPx = systemGestureLeftPx,
        systemGestureRightPx = systemGestureRightPx,
    )

    @Test
    fun aStripShorterThan200dpIsShieldedWhole() {
        val short = PxRect(left = 1000f, top = 1400f, right = 1100f, bottom = 1700f)

        assertEquals(listOf(short), plan(strip = short, density = 2f))
        assertEquals(listOf(short), plan(strip = short, density = 3f))
    }

    @Test
    fun aTallStripIsCutToABottomBandOf200dpAtDensity2() {
        val planned = plan(density = 2f)

        assertEquals(listOf(PxRect(1000f, 1300f, 1100f, 1700f)), planned)
        assertEquals(400f, planned.single().height, 0f)
    }

    @Test
    fun aTallStripIsCutToABottomBandOf200dpAtDensity3() {
        val planned = plan(density = 3f)

        assertEquals(listOf(PxRect(1000f, 1100f, 1100f, 1700f)), planned)
        assertEquals(600f, planned.single().height, 0f)
    }

    @Test
    fun theBandStaysInsideTheStripAndEndsAtItsBottom() {
        val planned = plan(density = 2f).single()

        assertEquals(strip.bottom, planned.bottom, 0f)
        assertEquals(strip.left, planned.left, 0f)
        assertEquals(strip.right, planned.right, 0f)
        assertTrue(planned.top >= strip.top)
        assertTrue(planned.bottom <= strip.bottom)
    }

    @Test
    fun theLeftThumbSideUsesTheLeftGestureInset() {
        val planned = plan(
            strip = leftStrip,
            thumbSide = ThumbSide.Left,
            systemGestureLeftPx = 48f,
            systemGestureRightPx = 0f,
        )

        assertEquals(listOf(PxRect(0f, 1300f, 100f, 1700f)), planned)
    }

    @Test
    fun theRightThumbSideUsesTheRightGestureInset() {
        val planned = plan(
            thumbSide = ThumbSide.Right,
            systemGestureLeftPx = 0f,
            systemGestureRightPx = 48f,
        )

        assertEquals(listOf(PxRect(1000f, 1300f, 1100f, 1700f)), planned)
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
    fun noBandIsRequestedForADegenerateStripOrDensity() {
        assertEquals(emptyList<PxRect>(), plan(strip = strip.copy(bottom = strip.top)))
        assertEquals(emptyList<PxRect>(), plan(strip = strip.copy(right = strip.left)))
        assertEquals(emptyList<PxRect>(), plan(density = 0f))
    }
}
