package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RailBowstringTest {
    private val shape = WaveShape(restInset = 24f, lead = 101f, margin = 61f, give = 24f)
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
        RailWaveFrame().apply { update(layout, geometry, shape, geometry.centerY(finger), edgeDistance, strength) }

    @Test
    fun theCurveMatchesTheReferenceShots() {
        REFERENCES.forEach { shot ->
            val sigma = RailWave.sigma(RailWave.tipRadius(REFERENCE_HEIGHT), shot.depth)
            shot.letters.forEach { (y, x) ->
                val drawn = REFERENCE_REST - shot.depth * RailWave.weight(y - shot.fingerY, sigma)
                assertEquals("depth ${shot.depth} at $y", x, drawn, ONE_PERCENT_OF_THE_WIDTH)
            }
        }
    }

    @Test
    fun thePeakNeverTurnsBack() {
        val peaks = (0..WIDTH.toInt()).map { shape.peak(WIDTH, it.toFloat()) }

        peaks.zipWithNext().forEach { (before, after) -> assertTrue("$before to $after", after >= before) }
    }

    @Test
    fun thePeakFollowsTheFingerOneToOneWellAheadOfIt() {
        listOf(11f, 24f, 100f, 200f).forEach { edge -> assertEquals(edge + 101f, shape.peak(WIDTH, edge), 0.01f) }
    }

    @Test
    fun thePeakLeavesRoomForTheBubble() {
        assertTrue(shape.peak(WIDTH, WIDTH * 2) <= WIDTH - 61f)
    }

    @Test
    fun theRubberBandHasNoKink() {
        val steps = (180..390).map { shape.peak(WIDTH, it + 1f) - shape.peak(WIDTH, it.toFloat()) }

        steps.zipWithNext().forEach { (before, after) -> assertTrue(abs(after - before) < 0.05f) }
    }

    @Test
    fun theWaveIsSymmetricAndTakesTheEndsAlongWhenPulledFar() {
        val far = frame(WIDTH)

        assertEquals(far.glyphOffset(12), far.glyphOffset(16), 0.01f)
        assertTrue(frame(24f).glyphOffset(0) < 8f)
        assertTrue(far.glyphOffset(0) > far.glyphOffset(14) * 0.2f)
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

    private class Shot(val depth: Float, val fingerY: Float, val letters: List<Pair<Float, Float>>)

    private companion object {
        const val WIDTH = 393f
        const val REFERENCE_HEIGHT = 984f
        const val REFERENCE_REST = 840f
        const val ONE_PERCENT_OF_THE_WIDTH = 9f
        val REFERENCES = listOf(
            Shot(199f, 1138f, listOf(778f to 804f, 931f to 727f, 1122f to 640f, 1351f to 731f, 1579f to 825f)),
            Shot(277f, 1230f, listOf(778f to 801f, 1007f to 669f, 1237f to 563f, 1465f to 677f, 1763f to 823f)),
            Shot(705f, 1250f, listOf(778f to 538f, 1007f to 277f, 1237f to 137f, 1465f to 251f, 1763f to 589f)),
            Shot(704f, 834f, listOf(778f to 144f, 1007f to 211f, 1237f to 459f, 1465f to 686f, 1763f to 814f)),
        )
    }
}
