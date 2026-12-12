package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperContrastTest {
    private val black = SrgbColor(0, 0, 0)
    private val white = SrgbColor(255, 255, 255)

    @Test
    fun blackOnWhiteIsTwentyOneToOne() {
        assertEquals(0.0, relativeLuminance(black), 0.0)
        assertEquals(1.0, relativeLuminance(white), 0.0)
        assertEquals(21.0, contrastRatio(black, white), 0.0)
        assertEquals(21.0, contrastRatio(white, black), 0.0)
    }

    @Test
    fun whiteOnWhiteIsOneToOne() {
        assertEquals(1.0, contrastRatio(white, white), 0.0)
    }

    @Test
    fun saturatedPrimariesUseWcagLuminanceCoefficients() {
        assertEquals(0.2126, relativeLuminance(SrgbColor(255, 0, 0)), 0.0)
        assertEquals(0.7152, relativeLuminance(SrgbColor(0, 255, 0)), 0.0)
        assertEquals(0.0722, relativeLuminance(SrgbColor(0, 0, 255)), 0.0)
    }

    @Test
    fun grey777777OnWhiteIsJustBelowFourPointFive() {
        val text = SrgbColor(0x77, 0x77, 0x77)
        val ratio = contrastRatio(text, white)

        assertEquals(4.478089453577214, ratio, 1e-9)
        assertTrue(ratio < 4.5)

        val decision = wallpaperScrim(white, text)
        assertEquals(ScrimDecision.Adaptive, decision)
        assertTrue(decision.required)
    }

    @Test
    fun grey767676OnWhiteIsJustAboveFourPointFive() {
        val text = SrgbColor(0x76, 0x76, 0x76)
        val ratio = contrastRatio(text, white)

        assertEquals(4.542224959605253, ratio, 1e-9)
        assertTrue(ratio >= 4.5)

        val decision = wallpaperScrim(white, text)
        assertEquals(ScrimDecision.None, decision)
        assertFalse(decision.required)
    }

    @Test
    fun missingWallpaperColourSelectsTheFixedScrim() {
        listOf(black, white, SrgbColor(0x77, 0x77, 0x77)).forEach { text ->
            val decision = wallpaperScrim(wallpaperColor = null, textColor = text)
            assertEquals(ScrimDecision.Fixed, decision)
            assertTrue(decision.required)
        }
    }

    @Test
    fun contrastAtLeastFourPointFiveSelectsNoScrim() {
        val decision = wallpaperScrim(white, black)

        assertEquals(ScrimDecision.None, decision)
        assertFalse(decision.required)
    }
}
