package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailWaveShapeTest {
    @Test
    fun theBubbleFitsBesideThePeakAtEveryTextSize() {
        listOf(1f, 1.3f, 2f).forEach { fontScale ->
            val density = Density(density = 1f, fontScale = fontScale)
            val diameter = compactLetterBubbleDiameter(density).value
            val path = bubblePath(density)
            val shape = waveShape(density)

            (0..WIDTH.toInt()).forEach { edge ->
                val peak = shape.peak(WIDTH, edge.toFloat())
                val near = path.centre(peak, diameter, dodge = 0f, WIDTH) - diameter / 2f
                assertTrue("over the letters at $edge, text $fontScale", near >= peak + path.letterGap - ROUNDING)
            }
        }
    }

    @Test
    fun thePeakStartsAtAQuarterOfTheWidthAndStopsShortlyAfter() {
        val shape = waveShape(Density(density = 1f))

        assertEquals(shape.restInset + 0.25f * WIDTH, shape.peak(WIDTH, 0f), ROUNDING)
        assertEquals(shape.restInset + 0.28f * WIDTH, shape.peak(WIDTH, WIDTH), ROUNDING)
        assertEquals(shape.peak(WIDTH, WIDTH), shape.maxPeak(WIDTH), ROUNDING)
    }

    private companion object {
        const val WIDTH = 393f
        const val ROUNDING = 0.01f
    }
}
