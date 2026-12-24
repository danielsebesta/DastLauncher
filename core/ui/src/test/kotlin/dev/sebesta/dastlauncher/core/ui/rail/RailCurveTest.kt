package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.hypot

class RailCurveTest {
    private val shape =
        WaveShape(restInset = 24f, lead = 72f, margin = 61f, give = 56f, tipRadius = TIP_RADIUS, reachShare = 0.6f)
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
    )

    private fun frame(layout: RailLayout, finger: Int, pull: Float): RailWaveFrame {
        val y = layout.geometry.centerY(finger)
        return RailWaveFrame().apply { update(layout, layout.geometry, shape, y, pull, strength = 1f) }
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
        assertTrue(sigmas.last() > sigmas.first())
    }

    @Test
    fun theTipStaysRoundOnARailOfAnyLength() {
        listOf(80f, 180f, 280f, 400f, 480f).forEach { height ->
            pulls.forEach { pull ->
                val depth = shape.depth(WIDTH, pull)
                val wanted = RailWave.tipRadius(height, TIP_RADIUS)
                val sigma = RailWave.sigma(wanted, depth, height)

                assertTrue(
                    "tip at $pull on $height",
                    sigma * sigma / depth >= wanted * RailWave.SMALLEST_TIP_SHARE * 0.999f,
                )
            }
        }
    }

    @Test
    fun theBellyOfALongRailLeavesItsEndsAlone() {
        val height = 480f
        val depth = shape.depth(WIDTH, WIDTH)

        assertTrue(RailWave.sigma(RailWave.tipRadius(height, TIP_RADIUS), depth, height) <= height / 4f)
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
                        layout.geometry.pitch,
                        frame.glyphOffset(index + 1) - frame.glyphOffset(index),
                    )
                    assertTrue(
                        "$gap between $index and ${index + 1}, finger $finger, pull $pull",
                        gap >= layout.geometry.pitch,
                    )
                }
            }
        }
    }

    @Test
    fun theEndsOfTheRailStayPutWhenItsMiddleIsTouched() {
        val layout = layout(entries = 20)
        val frame = frame(layout, finger = 10, pull = 24f)

        assertTrue(frame.glyphOffset(10) > 60f)
        assertTrue(frame.glyphOffset(0) < 4f)
        assertTrue(frame.glyphOffset(19) < 4f)
    }

    @Test
    fun atRestNoLetterLeavesTheEdge() {
        val layout = layout(entries = 16)
        val frame = RailWaveFrame().apply {
            update(layout, layout.geometry, shape, layout.geometry.centerY(5), 300f, strength = 0f)
        }

        (0 until 16).forEach { index -> assertEquals(0f, frame.glyphOffset(index), 0f) }
    }

    private companion object {
        const val WIDTH = 393f
        const val TIP_RADIUS = 60f
    }
}
