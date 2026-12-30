package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailBowstringTest {
    private val shape = WaveShape(restInset = 24f, margin = 61f, baseShare = 0.25f, peakShare = 0.28f)
    private val layout = RailLayout.compute(
        windowWidth = WIDTH,
        top = 330f,
        bottom = 740f,
        entryCount = 28,
        stripWidth = 48f,
        closestPitch = 14f,
        widestPitch = 20f,
        thumbSide = ThumbSide.Right,
    )
    private val geometry = layout.geometry

    private fun frame(edgeDistance: Float, finger: Int = 14, strength: Float = 1f) =
        RailWaveFrame().apply {
            update(layout, shape, geometry.centerY(finger), edgeDistance, strength)
        }

    @Test
    fun thePeakNeverTurnsBackAndStaysCapped() {
        val peaks = (0..WIDTH.toInt()).map { shape.peak(WIDTH, it.toFloat()) }

        peaks.zipWithNext().forEach { (before, after) -> assertTrue("$before to $after", after >= before) }
        assertEquals(24f + WIDTH * 0.28f, peaks.last(), 0.01f)
    }

    @Test
    fun theWaveIsSymmetricAndItsSpreadFollowsTheRailHeight() {
        val frame = frame(WIDTH)
        val sigma = RailWave.sigma(geometry.pitch * geometry.count)

        assertEquals(frame.glyphOffset(12), frame.glyphOffset(16), 0.01f)
        assertEquals(RailWave.SIGMA_SHARE * geometry.pitch * geometry.count, sigma, 0.01f)
        assertTrue(frame.glyphOffset(0) < frame.glyphOffset(14))
    }

    @Test
    fun lettersRestDimmedAndRiseToFullAtThePeak() {
        assertEquals(RailWave.REST_OPACITY, frame(24f, strength = 0f).glyphOpacity(14), 0f)
        assertEquals(1f, frame(24f).glyphOpacity(14), 0.01f)
        assertTrue(frame(24f).glyphOpacity(0) < frame(24f).glyphOpacity(10))
    }

    @Test
    fun theSelectedLetterKeepsFullOpacityAtRestAndThroughoutTheWave() {
        for (strength in listOf(0f, 0.5f, 1f, -0.2f)) {
            val wave = frame(24f, strength = strength)
            assertEquals(1f, wave.glyphOpacity(14, selected = true), 0f)
            assertTrue(wave.glyphOpacity(0) < 1f)
        }
    }

    @Test
    fun theReleaseOvershootStaysInsideTheEdge() {
        assertTrue(frame(300f, strength = -0.2f).glyphOffset(14) in -24f..0f)
    }

    @Test
    fun aRailWithoutHeightStaysFinite() {
        assertEquals(1f, RailWave.weight(0f, RailWave.sigma(0f)), 0f)
        assertEquals(0f, RailWave.weight(5f, RailWave.sigma(0f)), 0f)
    }

    private companion object {
        const val WIDTH = 393f
    }
}
