package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RailBowstringTest {
    private val shape =
        WaveShape(restInset = 24f, lead = 72f, margin = 61f, give = 56f, tipRadius = 60f, reachShare = 0.6f)
    private val layout = RailLayout.compute(
        windowWidth = WIDTH,
        railTop = 330f,
        columnBottom = 740f,
        entryCount = 28,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 20f,
        thumbSide = ThumbSide.Right,
    )
    private val geometry = layout.geometry

    private fun frame(edgeDistance: Float, finger: Int = 14, strength: Float = 1f) =
        RailWaveFrame().apply {
            update(layout, layout.geometry, shape, geometry.centerY(finger), edgeDistance, strength)
        }

    @Test
    fun thePeakNeverTurnsBack() {
        val peaks = (0..WIDTH.toInt()).map { shape.peak(WIDTH, it.toFloat()) }

        peaks.zipWithNext().forEach { (before, after) -> assertTrue("$before to $after", after >= before) }
    }

    @Test
    fun thePeakFollowsTheFingerOneToOneWellAheadOfIt() {
        listOf(11f, 24f, 60f, 100f).forEach { edge -> assertEquals(edge + 72f, shape.peak(WIDTH, edge), 0.01f) }
    }

    @Test
    fun thePeakStaysOnItsSideOfTheScreen() {
        assertTrue(shape.peak(WIDTH, WIDTH * 2) <= WIDTH * 0.6f)
    }

    @Test
    fun theRubberBandHasNoKink() {
        val steps = (80..390).map { shape.peak(WIDTH, it + 1f) - shape.peak(WIDTH, it.toFloat()) }

        steps.zipWithNext().forEach { (before, after) -> assertTrue(abs(after - before) < 0.05f) }
    }

    @Test
    fun theWaveIsSymmetricAndLeavesTheEndsNearTheEdgeEvenWhenPulledFar() {
        val far = frame(WIDTH)

        assertEquals(far.glyphOffset(12), far.glyphOffset(16), 0.01f)
        assertTrue(frame(24f).glyphOffset(0) < 8f)
        assertTrue(far.glyphOffset(0) < far.glyphOffset(14) * 0.15f)
    }

    @Test
    fun theReleaseOvershootStaysInsideTheEdge() {
        assertTrue(frame(300f, strength = -0.2f).glyphOffset(14) in -24f..0f)
    }

    @Test
    fun aRailWithoutHeightStaysFinite() {
        assertEquals(1f, RailWave.weight(0f, RailWave.sigma(RailWave.tipRadius(0f), 100f)), 0f)
        assertEquals(0f, RailWave.weight(5f, RailWave.sigma(RailWave.tipRadius(0f), 100f)), 0f)
    }

    private companion object {
        const val WIDTH = 393f
    }
}
