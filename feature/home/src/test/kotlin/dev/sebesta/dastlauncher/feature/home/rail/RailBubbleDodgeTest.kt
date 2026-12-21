package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailBubbleDodgeTest {
    private val bubble = 48f

    @Test
    fun theBubbleStaysBesideTheWaveWhileItStillFits() {
        val dodge = RailBubbleDodge()

        assertFalse(dodge.update(bubbleRoom = 120f, bubbleDiameter = bubble))
        assertFalse(dodge.update(bubbleRoom = 0f, bubbleDiameter = bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun theBubbleJumpsOnlyWhenItNoLongerFitsAndComesBackOneDiameterLater() {
        val dodge = RailBubbleDodge()

        assertTrue(dodge.update(bubbleRoom = -1f, bubbleDiameter = bubble))
        assertTrue(dodge.dodging)
        assertFalse(dodge.update(bubbleRoom = bubble - 1f, bubbleDiameter = bubble))
        assertTrue(dodge.dodging)
        assertTrue(dodge.update(bubbleRoom = bubble, bubbleDiameter = bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun movingBetweenTheThresholdsNeverOscillates() {
        val dodge = RailBubbleDodge()
        dodge.update(bubbleRoom = -1f, bubbleDiameter = bubble)

        repeat(8) { step ->
            val room = if (step % 2 == 0) 1f else bubble - 1f
            assertFalse(dodge.update(room, bubble))
            assertTrue(dodge.dodging)
        }
    }

    @Test
    fun resetClearsTheDodge() {
        val dodge = RailBubbleDodge()
        dodge.update(bubbleRoom = -1f, bubbleDiameter = bubble)

        dodge.reset()

        assertFalse(dodge.dodging)
    }

    @Test
    fun nonFiniteInputsNeverFlipTheState() {
        val dodge = RailBubbleDodge()

        assertFalse(dodge.update(Float.NaN, bubble))
        assertFalse(dodge.update(Float.NEGATIVE_INFINITY, bubble))
        assertFalse(dodge.dodging)
    }

    @Test
    fun onAPhoneTheBubbleJumpsOnlyNearTheFarEdgeOnBothSides() {
        val production = WaveShape(
            base = 0f,
            restInset = 24f,
            gap = 8f,
            margin = 16f,
            glyphHalfWidth = 9f,
            baseShare = 0.27f,
        )
        ThumbSide.entries.forEach { side ->
            val layout = RailLayout.compute(
                windowWidth = 412f,
                railTop = 200f,
                columnBottom = 780f,
                entryCount = 28,
                stripWidth = 48f,
                minPitch = 16f,
                maxPitch = 28f,
                thumbSide = side,
            )
            val dodge = RailBubbleDodge()
            val firstJump = (0..412).first { finger ->
                dodge.update(production.bubbleRoom(layout, finger.toFloat(), bubble), bubble)
            }
            val peakAtJump = production.peakEdgeDistance(layout, firstJump.toFloat())

            assertTrue("peak $peakAtJump", peakAtJump > 412f - 16f - 9f - 8f - bubble - 1f)
            assertTrue("finger $firstJump", firstJump > 412f / 2)
        }
    }
}
