package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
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
            val covered = path.coveredFrom(WIDTH, diameter)

            (0..covered.toInt()).forEach { edge ->
                val peak = shape.peak(WIDTH, edge.toFloat())
                val near = path.centre(peak, edge.toFloat(), diameter, hop = 0f, WIDTH) - diameter / 2f
                assertTrue("over the letters at $edge, text $fontScale", near >= peak + path.letterGap - ROUNDING)
            }
        }
    }

    private companion object {
        const val WIDTH = 393f
        const val ROUNDING = 0.01f
    }
}
