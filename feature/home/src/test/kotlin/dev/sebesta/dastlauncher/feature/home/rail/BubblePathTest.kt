package dev.sebesta.dastlauncher.feature.home.rail

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BubblePathTest {
    private val shape = WaveShape(restInset = 24f, lead = 101f, margin = 61f, give = 24f)
    private val path = BubblePath(
        letterGap = 11f,
        fingerGap = 44f,
        edgePadding = 10f,
        tremble = 4f,
        hopLift = 44f,
    )
    private val side = BubbleSide()

    private fun centre(edge: Float, hop: Float) =
        path.centre(shape.peak(WIDTH, edge), edge, DIAMETER, hop, WIDTH)

    private fun moveTo(edge: Float) = side.update(edge, shape.peak(WIDTH, edge), path.tremble)

    @Test
    fun theBubbleIsPushedAheadBesideTheLetter() {
        listOf(24f, 131f, 197f, 300f).forEach { edge ->
            assertEquals(shape.peak(WIDTH, edge) + 31f, centre(edge, hop = 0f), 0.01f)
        }
    }

    @Test
    fun itStaysInItsPlaceAsLongAsTheFingerIsNotBeyondTheLetters() {
        for (edge in 24..330) {
            moveTo(edge.toFloat())
            assertFalse("hopped early at $edge", side.behindFinger)
            assertTrue("covered at $edge", centre(edge.toFloat(), 0f) - DIAMETER / 2f > edge)
        }
        assertEquals("rests at the edge", WIDTH - 10f, centre(330f, 0f) + DIAMETER / 2f, 6f)

        assertTrue(moveTo(333f))
        assertTrue(side.behindFinger)
    }

    @Test
    fun behindTheFingerItStaysClearOfTheFingerAndTheLetters() {
        listOf(333f, 345f, 360f, WIDTH).forEach { edge ->
            val near = centre(edge, hop = 1f) + DIAMETER / 2f

            assertTrue("covered at $edge", near <= edge - 44f)
            assertTrue("over the letters at $edge", near <= shape.peak(WIDTH, edge) - 11f)
        }
    }

    @Test
    fun aTremblingFingerHopsOnce() {
        val hops = listOf(330f, 333f, 331f, 334f, 330f, 333f, 329f, 333f).count(::moveTo)

        assertEquals(1, hops)
    }

    @Test
    fun itComesBackAsSoonAsTheFingerIsOnTheOtherSideOfTheLettersAgain() {
        moveTo(340f)
        assertTrue(moveTo(327f))
        assertFalse(side.behindFinger)

        moveTo(340f)
        side.reset()
        assertFalse(side.behindFinger)
    }

    @Test
    fun theHopRisesOverTheFingerAndLandsLevelWithIt() {
        assertEquals(0f, path.lift(0f), 0f)
        assertEquals(44f, path.lift(0.5f), 0.01f)
        assertEquals(0f, path.lift(1f), 0.01f)
    }

    @Test
    fun theBubbleIsNeverCutOff() {
        listOf(0f, 100f, WIDTH).forEach { edge ->
            listOf(-0.2f, 0f, 0.5f, 1f, 1.2f).forEach { hop ->
                val centre = centre(edge, hop)
                assertTrue(centre - DIAMETER / 2f >= 10f && centre + DIAMETER / 2f <= WIDTH - 10f)
            }
        }
    }

    private companion object {
        const val WIDTH = 393f
        const val DIAMETER = 40f
    }
}
