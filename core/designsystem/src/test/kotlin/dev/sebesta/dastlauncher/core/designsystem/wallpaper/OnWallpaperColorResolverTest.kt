package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OnWallpaperColorResolverTest {
    private val white = Color.White
    private val black = Color.Black
    private val midGrey = Color(0xFF808080)
    private val greys = (0..255 step 5).map { Color(it, it, it) }
    private val percentSteps = (0..80 step 5).map { it / 100f }
    private val yellowMothOnBlack = WallpaperHint(
        colors = listOf(Color(0xFFF1B328), Color(0xFFE08A32), Color(0xFFF0D34E)),
        supportsDarkText = false,
    )

    @Test
    fun `dark wallpaper gets light text and no scrim`() {
        val colors = resolveOnWallpaperColors(WallpaperHint(listOf(black), supportsDarkText = false), dim = 0f)

        assertEquals(Color.White, colors.onWallpaper)
        assertEquals(0f, colors.scrim.alpha, 0f)
    }

    @Test
    fun `light wallpaper with the dark text hint gets dark text and no scrim`() {
        val colors = resolveOnWallpaperColors(WallpaperHint(listOf(white), supportsDarkText = true), dim = 0f)

        assertTrue(colors.onWallpaper.red < 0.2f)
        assertEquals(0f, colors.scrim.alpha, 0f)
    }

    @Test
    fun `dimming a light wallpaper switches to light text`() {
        val hint = WallpaperHint(listOf(Color(0xFFE0E0E0)), supportsDarkText = true)

        val colors = resolveOnWallpaperColors(hint, dim = 0.85f)

        assertEquals(Color.White, colors.onWallpaper)
    }

    @Test
    fun `vivid colours without the dark text hint keep light text at every dim`() {
        percentSteps.forEach { dim ->
            assertEquals("dim $dim", Color.White, resolveOnWallpaperColors(yellowMothOnBlack, dim).onWallpaper)
        }
    }

    @Test
    fun `no reported colour turns text dark without the hint`() {
        greys.forEach { grey ->
            val hint = WallpaperHint(listOf(grey), supportsDarkText = false)
            percentSteps.forEach { dim ->
                assertEquals("$grey at dim $dim", Color.White, resolveOnWallpaperColors(hint, dim).onWallpaper)
            }
        }
    }

    @Test
    fun `a small dark motif does not turn text light on a hinted wallpaper`() {
        listOf(
            listOf(Color(0xFF1B5E20)),
            listOf(Color.White, Color(0xFF0D47A1)),
            listOf(Color(0xFFE8F1FB), Color(0xFFB71C1C), Color(0xFF12306B)),
        ).forEach { colors ->
            val hint = WallpaperHint(colors, supportsDarkText = true)

            listOf(0f, 0.25f).forEach { dim ->
                assertEquals("$colors", dim, effectiveWallpaperDim(hint, dim), 0f)
                assertTrue("$colors at $dim", resolveOnWallpaperColors(hint, dim).onWallpaper.red < 0.2f)
            }
            assertEquals("$colors", white, resolveOnWallpaperColors(hint, dim = 0.8f).onWallpaper)
        }
    }

    @Test
    fun `more dim never turns light text dark`() {
        greys.forEach { grey ->
            val light = percentSteps.map { dim ->
                resolveOnWallpaperColors(WallpaperHint(listOf(grey), supportsDarkText = true), dim).onWallpaper ==
                    Color.White
            }
            assertEquals("$grey", light.sorted(), light)
        }
    }

    @Test
    fun `a wallpaper that reports no colours gets light text on the fixed scrim`() {
        val colors = resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f)

        assertEquals(Color.White, colors.onWallpaper)
        assertTrue(colors.scrim.alpha > 0f)
        assertTrue(contrast(colors.onWallpaperVariant, colors.scrim.compositeOver(Color.White)) >= MIN_TEXT_CONTRAST)
    }

    @Test
    fun `mixed wallpapers get a scrim that restores contrast for every colour`() {
        val hint = WallpaperHint(listOf(white, midGrey, black), supportsDarkText = false)

        val colors = resolveOnWallpaperColors(hint, dim = 0f)

        assertTrue(colors.scrim.alpha > 0f)
        hint.colors.forEach { background ->
            val behindText = colors.scrim.compositeOver(background)
            assertTrue(contrast(colors.onWallpaper, behindText) >= MIN_TEXT_CONTRAST)
            assertTrue(contrast(colors.onWallpaperVariant, behindText) >= MIN_TEXT_CONTRAST)
        }
    }

    @Test
    fun `contrast of black on white is 21`() {
        assertEquals(21f, contrast(black, white), 0.01f)
    }

    @Test
    fun `the shadow is the opposite tone of the text`() {
        val onDark = resolveOnWallpaperColors(WallpaperHint(listOf(black), supportsDarkText = false), dim = 0f)
        val onLight = resolveOnWallpaperColors(WallpaperHint(listOf(white), supportsDarkText = true), dim = 0f)

        assertEquals(Color.Black, onDark.shadow.color.copy(alpha = 1f))
        assertEquals(Color.White, onLight.shadow.color.copy(alpha = 1f))
        assertTrue(onDark.shadow.color.alpha in 0.1f..0.5f)
    }

    @Test
    fun `the halo is sized in dp so it lifts text the same on every density`() {
        val hint = WallpaperHint(listOf(black), supportsDarkText = false)
        val mdpi = resolveOnWallpaperColors(hint, dim = 0f, density = 1f)
        val dense = resolveOnWallpaperColors(hint, dim = 0f, density = 2.625f)

        assertEquals(mdpi.shadow.blurRadius * 2.625f, dense.shadow.blurRadius, 0.001f)
        assertEquals(mdpi.shadow.offset.y * 2.625f, dense.shadow.offset.y, 0.001f)
        assertTrue(mdpi.shadow.blurRadius >= 2f)
    }

    @Test
    fun `the pressed container is the opposite tone of the text at a fixed share`() {
        val onDark = resolveOnWallpaperColors(WallpaperHint(listOf(black), supportsDarkText = false), dim = 0f)
        val onLight = resolveOnWallpaperColors(WallpaperHint(listOf(white), supportsDarkText = true), dim = 0f)

        assertEquals(Color.Black, onDark.container.copy(alpha = 1f))
        assertEquals(Color.White, onLight.container.copy(alpha = 1f))
        assertTrue(onDark.container.alpha in 0.1f..0.5f)
    }

    @Test
    fun `the top scrim is the scrim tone at a fixed subtle alpha on either wallpaper`() {
        val onDark = resolveOnWallpaperColors(WallpaperHint(listOf(black), supportsDarkText = false), dim = 0f)
        val onLight = resolveOnWallpaperColors(WallpaperHint(listOf(white), supportsDarkText = true), dim = 0f)
        val noColours = resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f)

        assertEquals(Color.Black, onDark.topScrim.copy(alpha = 1f))
        assertEquals(Color.White, onLight.topScrim.copy(alpha = 1f))
        assertEquals(Color.Black, noColours.topScrim.copy(alpha = 1f))
        listOf(onDark, onLight, noColours).forEach { colors ->
            assertTrue(colors.topScrim.alpha in 0.2f..0.5f)
        }
    }

    @Test
    fun `shadowed text keeps its style and gains the shadow`() {
        val colors = resolveOnWallpaperColors(WallpaperHint(listOf(black), supportsDarkText = false), dim = 0f)

        val style = colors.shadowed(TextStyle())

        assertEquals(colors.shadow, style.shadow)
    }
}
