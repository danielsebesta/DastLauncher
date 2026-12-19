package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperHintTest {
    @Test
    fun `a refusing wallpaper service reads as no colours`() {
        val hint = wallpaperHintOrNone { throw SecurityException("the wallpaper service refused the caller") }

        assertEquals(WallpaperHint.NoColors, hint)
    }

    @Test
    fun `a wallpaper service that answers nothing reads as no colours`() {
        assertEquals(WallpaperHint.NoColors, wallpaperHintOrNone { null })
    }

    @Test
    fun `the dark text estimate follows the most prominent colour`() {
        assertTrue(estimatesDarkText(listOf(Color.White)))
        assertFalse(estimatesDarkText(listOf(Color.Black)))
        assertFalse(estimatesDarkText(listOf(Color.Black, Color.White)))
    }

    @Test
    fun `a wallpaper reporting no colours gets the light text instead of throwing`() {
        assertFalse(estimatesDarkText(emptyList()))
    }
}
