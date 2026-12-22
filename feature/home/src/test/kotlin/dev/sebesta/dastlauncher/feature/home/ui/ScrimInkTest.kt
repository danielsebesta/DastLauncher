package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrimInkTest {
    @Test
    fun lightTextOnBothKeepsItsInkWhileScrubbing() {
        assertTrue(sameInk(onScrim = Color(0xFFE6E0E9), onWallpaper = Color.White))
        assertTrue(sameInk(onScrim = Color(0xFF1D1B20), onWallpaper = Color.Black))
    }

    @Test
    fun aLightThemeOverADarkWallpaperStillChangesItsInk() {
        assertFalse(sameInk(onScrim = Color(0xFF1D1B20), onWallpaper = Color.White))
    }
}
