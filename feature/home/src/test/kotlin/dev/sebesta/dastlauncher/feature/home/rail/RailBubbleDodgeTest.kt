package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailBubbleDodgeTest {
    private val right = layout(ThumbSide.Right)
    private val left = layout(ThumbSide.Left)
    private val peak = 282f
    private val gap = 14f
    private val bubble = 48f
    private val engage = RailBubbleDodge.engageDistance(peak, gap, bubble)
    private val disengage = RailBubbleDodge.disengageDistance(peak, gap, bubble)

    private fun layout(side: ThumbSide) = RailLayout.compute(
        windowWidth = 360f,
        railTop = 300f,
        columnBottom = 684f,
        entryCount = 27,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 30f,
        thumbSide = side,
    )

    private fun edgeDistance(layout: RailLayout, fromEdge: Float): Float =
        if (layout.thumbSide == ThumbSide.Right) layout.edgeDistance(360f - fromEdge) else layout.edgeDistance(fromEdge)

    @Test
    fun theEngageThresholdTriggersOnlyAtTheCenterOfTheBubbleOnTheFarSide() {
        val dodge = RailBubbleDodge()

        assertFalse(dodge.update(edgeDistance(right, engage - 1f), peak, gap, bubble))
        assertFalse(dodge.dodging)
        assertTrue(dodge.update(edgeDistance(right, engage), peak, gap, bubble))
        assertTrue(dodge.dodging)
    }

    @Test
    fun theRightHandEngagesWhenTheFingerPassesTheBubbleAndClearsOnTheWayBack() {
        val dodge = RailBubbleDodge()

        assertTrue(dodge.update(edgeDistance(right, engage), peak, gap, bubble))
        assertTrue(dodge.dodging)
        assertFalse(dodge.update(edgeDistance(right, engage + 40f), peak, gap, bubble))
        assertTrue(dodge.dodging)
        assertTrue(dodge.update(edgeDistance(right, disengage), peak, gap, bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun theLeftHandMirrorsTheSameThresholds() {
        val dodge = RailBubbleDodge()

        assertTrue(dodge.update(edgeDistance(left, engage), peak, gap, bubble))
        assertTrue(dodge.dodging)
        assertFalse(dodge.update(edgeDistance(left, engage + 40f), peak, gap, bubble))
        assertTrue(dodge.dodging)
        assertTrue(dodge.update(edgeDistance(left, disengage), peak, gap, bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun movingBetweenTheThresholdsNeverOscillates() {
        val dodge = RailBubbleDodge()
        dodge.update(edgeDistance(right, engage), peak, gap, bubble)

        repeat(8) { step ->
            val fromEdge = if (step % 2 == 0) disengage + 1f else engage - 1f
            assertFalse(dodge.update(edgeDistance(right, fromEdge), peak, gap, bubble))
            assertTrue(dodge.dodging)
        }
    }

    @Test
    fun belowTheEngageThresholdTheBubbleStaysPut() {
        val dodge = RailBubbleDodge()

        assertFalse(dodge.update(edgeDistance(right, disengage), peak, gap, bubble))
        assertFalse(dodge.dodging)
        assertFalse(dodge.update(edgeDistance(right, engage - 1f), peak, gap, bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun resetClearsTheDodgeAndRepeatedResetChangesNothing() {
        val dodge = RailBubbleDodge()
        dodge.update(edgeDistance(right, engage), peak, gap, bubble)

        dodge.reset()
        assertFalse(dodge.dodging)
        dodge.reset()
        assertFalse(dodge.dodging)
        assertFalse(dodge.update(edgeDistance(right, engage - 1f), peak, gap, bubble))
    }

    @Test
    fun nonFiniteInputsNeverFlipTheState() {
        val dodge = RailBubbleDodge()

        assertFalse(dodge.update(Float.NaN, peak, gap, bubble))
        assertFalse(dodge.dodging)
        assertFalse(dodge.update(Float.POSITIVE_INFINITY, peak, gap, bubble))
        assertFalse(dodge.dodging)
    }
}
