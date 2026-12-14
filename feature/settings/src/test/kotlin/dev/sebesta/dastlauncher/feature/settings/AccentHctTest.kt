package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.ui.AccentHct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccentHctTest {
    @Test
    fun aColourRoundTripsThroughItsHctCoordinates() {
        val argb = 0xFF1E88E5.toInt()
        val hct = AccentHct.of(argb)

        assertEquals(argb, AccentHct(hct.hue, hct.chroma, hct.tone).toArgb())
    }

    @Test
    fun theCoordinatesOfAColourSitInsideTheSliderRanges() {
        val hct = AccentHct.of(0xFFE53935.toInt())

        assertTrue(hct.hue in AccentHct.HUE_RANGE.start.toDouble()..AccentHct.HUE_RANGE.endInclusive.toDouble())
        assertTrue(
            hct.chroma in AccentHct.CHROMA_RANGE.start.toDouble()..AccentHct.CHROMA_RANGE.endInclusive.toDouble(),
        )
        assertTrue(hct.tone in AccentHct.TONE_RANGE.start.toDouble()..AccentHct.TONE_RANGE.endInclusive.toDouble())
    }

    @Test
    fun aSliderPositionProducesAnOpaqueColour() {
        val argb = AccentHct(hue = 195.0, chroma = 48.0, tone = 50.0).toArgb()

        assertEquals(0xFF000000.toInt(), argb and 0xFF000000.toInt())
    }
}
