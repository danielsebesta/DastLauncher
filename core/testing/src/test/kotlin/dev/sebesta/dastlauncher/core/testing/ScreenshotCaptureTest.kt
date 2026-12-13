package dev.sebesta.dastlauncher.core.testing

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotCaptureTest {
    @Test
    fun pureWhiteIsTheBlankOfAnUnswappedSurface() {
        assertTrue(isBlankPixel(0xFFFFFFFF.toInt()))
    }

    @Test
    fun fullyTransparentIsBlankWhateverItsRgbBitsAre() {
        assertTrue(isBlankPixel(0x00000000))
        assertTrue(isBlankPixel(0x00112233))
    }

    @Test
    fun nearWhiteThemeSurfacesCarryAPicture() {
        // Material light surfaces are off-white (0xFFFFFBFE and kin), never pure white.
        assertFalse(isBlankPixel(0xFFFFFBFE.toInt()))
        assertFalse(isBlankPixel(0xFFFEF7FF.toInt()))
    }

    @Test
    fun darkAndNearlyTransparentPixelsCarryAPicture() {
        assertFalse(isBlankPixel(0xFF000000.toInt()))
        assertFalse(isBlankPixel(0xFF1B2530.toInt()))
        assertFalse(isBlankPixel(0x01FFFFFF))
        assertFalse(isBlankPixel(0x80FFFFFF.toInt()))
    }

    @Test
    fun aUniformCaptureIsBlankWhateverItsColourIs() {
        // #FAFAFA is the window background an unswapped Robolectric surface copies back as; it is no
        // picture either, and neither is a uniform black a not-yet-drawn surface could show.
        val windowBackground = 0xFFFAFAFA.toInt()
        assertTrue(isBlankCaptureSamples(listOf(windowBackground, windowBackground, windowBackground)))
        assertTrue(isBlankCaptureSamples(listOf(0xFF000000.toInt(), 0xFF000000.toInt())))
    }

    @Test
    fun allWhiteOrAllTransparentMixedIsStillBlank() {
        assertTrue(isBlankCaptureSamples(listOf(0xFFFFFFFF.toInt(), 0x00000000, 0xFFFFFFFF.toInt())))
    }

    @Test
    fun twoColoursCarryAPictureAndAnEmptyCaptureIsBlank() {
        assertTrue(isBlankCaptureSamples(emptyList()))
        assertFalse(
            isBlankCaptureSamples(listOf(0xFFFFFBFE.toInt(), 0xFF1B2530.toInt(), 0xFFFFFBFE.toInt())),
        )
    }
}
