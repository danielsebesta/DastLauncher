package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class RailCurveTest {
    private val shape = WaveShape(restInset = 24f, lead = 101f, margin = 61f, give = 24f, tipRadius = TIP_RADIUS)
    private val pulls = (24..WIDTH.toInt() step 8).map { it.toFloat() }

    private fun layout(entries: Int) = RailLayout.compute(
        windowWidth = WIDTH,
        railTop = 333f,
        columnBottom = 761f,
        entryCount = entries,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 20f,
        thumbSide = ThumbSide.Right,
        room = RailRoom(top = 175f, bottom = 849f, pitch = 27f),
    )

    private fun frame(layout: RailLayout, finger: Int, pull: Float): RailWaveFrame {
        val y = layout.geometry.centerY(finger)
        val open = RailUnfold().apply { start(y) }.geometry(layout)
        return RailWaveFrame().apply { update(layout, open, shape, y, pull, strength = 1f) }
    }

    @Test
    fun theTipIsRoundAndHasNoCusp() {
        pulls.forEach { pull ->
            val depth = shape.depth(WIDTH, pull)
            val sigma = RailWave.sigma(TIP_RADIUS, depth)
            fun x(y: Float) = depth * RailWave.weight(y, sigma)

            assertEquals("uneven arms at $pull", x(1f), x(-1f), 0f)
            assertTrue("a cusp at $pull", x(0f) - x(1f) < 0.02f)
            assertEquals("tip radius at $pull", x(0f) - x(10f), 10f * 10f / (2f * TIP_RADIUS), 0.03f)
        }
    }

    @Test
    fun theCurveBendsWithoutAnyKink() {
        pulls.forEach { pull ->
            val depth = shape.depth(WIDTH, pull)
            val sigma = RailWave.sigma(TIP_RADIUS, depth)
            val slopes = (-300..300).map { y ->
                depth * (RailWave.weight(y + 1f, sigma) - RailWave.weight(y.toFloat(), sigma))
            }

            slopes.zipWithNext().forEach { (before, after) ->
                assertTrue("a kink at $pull", abs(after - before) < 0.02f)
            }
        }
    }

    @Test
    fun theBellyGrowsWithThePull() {
        val sigmas = pulls.map { RailWave.sigma(TIP_RADIUS, shape.depth(WIDTH, it)) }

        sigmas.zipWithNext().forEach { (before, after) -> assertTrue(after >= before) }
        assertTrue(sigmas.last() > sigmas.first() * 1.5f)
    }

    @Test
    fun aShortRailKeepsTheSameRoundTip() {
        assertEquals(TIP_RADIUS, RailWave.tipRadius(railHeight = 160f, smallest = TIP_RADIUS), 0f)
        assertTrue(RailWave.tipRadius(railHeight = 600f, smallest = TIP_RADIUS) > TIP_RADIUS)
    }

    @Test
    fun neighboursNeverCrowdAtAnyPull() {
        val layout = layout(entries = 16)
        (0 until 16).forEach { finger ->
            pulls.forEach { pull ->
                val frame = frame(layout, finger, pull)
                (0 until 15).forEach { index ->
                    val gap = hypot(
                        frame.glyphY(index + 1) - frame.glyphY(index),
                        frame.glyphOffset(index + 1) - frame.glyphOffset(index),
                    )
                    assertTrue("$gap between $index and ${index + 1}, finger $finger, pull $pull", gap >= 24f)
                }
            }
        }
    }

    @Test
    fun aFullAlphabetGetsMoreAirToo() {
        val layout = layout(entries = 28)

        assertTrue(frame(layout, finger = 14, pull = 200f).let { it.glyphY(1) - it.glyphY(0) } > layout.geometry.pitch)
    }

    @Test
    fun pullingMovesLettersOnlySideways() {
        val layout = layout(entries = 16)
        val near = frame(layout, finger = 5, pull = 24f)
        val far = frame(layout, finger = 5, pull = 380f)

        (0 until 16).forEach { index -> assertEquals(near.glyphY(index), far.glyphY(index), 0f) }
    }

    @Test
    fun atRestTheRailKeepsItsCompactPlaces() {
        val layout = layout(entries = 16)
        val open = RailUnfold().apply { start(layout.geometry.centerY(5)) }.geometry(layout)
        val frame = RailWaveFrame().apply {
            update(layout, open, shape, layout.geometry.centerY(5), 300f, strength = 0f)
        }

        (0 until 16).forEach { index -> assertEquals(layout.geometry.centerY(index), frame.glyphY(index), 0.001f) }
    }

    private companion object {
        const val WIDTH = 393f
        const val TIP_RADIUS = 80f
    }
}
