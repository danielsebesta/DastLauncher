package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class WallpaperAccentsTest {
    private val light = lightColorScheme().wallpaperAccents()
    private val dark = darkColorScheme().wallpaperAccents()

    @Test
    fun `light text on a dark wallpaper takes the dark scheme's accents`() {
        val colors = resolveOnWallpaperColors(WallpaperHint(listOf(Color.Black), supportsDarkText = false), dim = 0f)
            .withAccents(onLight = light, onDark = dark)

        assertEquals(dark, colors.accents)
        assertEquals(darkColorScheme().primaryContainer, colors.accents.container)
    }

    @Test
    fun `dark text on a light wallpaper takes the light scheme's accents`() {
        val colors = resolveOnWallpaperColors(WallpaperHint(listOf(Color.White), supportsDarkText = true), dim = 0f)
            .withAccents(onLight = light, onDark = dark)

        assertEquals(light, colors.accents)
    }

    @Test
    fun `a dim that flips the text tone flips the accents with it`() {
        val hint = WallpaperHint(listOf(Color.White), supportsDarkText = true)
        val dimmed = resolveOnWallpaperColors(hint, dim = 0.9f).withAccents(onLight = light, onDark = dark)

        assertEquals(dark, dimmed.accents)
    }

    @Test
    fun `without accents the roles stay unspecified`() {
        assertEquals(WallpaperAccents.Unspecified, resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f).accents)
    }
}
