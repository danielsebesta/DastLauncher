package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The glance header reads on any wallpaper: wherever its colours do not all read with a wide margin, the header
 * scrim keeps the clock and its muted tone at 3:1 and the date and small text at 4.5:1 over every pixel from black to
 * white, at the dim home draws; a dark wallpaper gets no header scrim at all.
 */
class HeaderScrimTest {
    private val greys = (0..255 step GREY_STEP).map { Color(it, it, it) }
    private val navy = Color(0xFF10101C)

    // The stock wallpaper's light cloud, as measured behind the clock on the emulator with no dim.
    private val stockCloud = Color(0xFFDDE1EC)
    private val userDims = listOf(0f, 0.25f, 0.5f)

    /** Every pixel the header may sit on, through the dim and the header scrim, keeps the header's inks readable. */
    private fun assertHeaderReadsOverAnyPixel(hint: WallpaperHint, userDim: Float) {
        val dim = effectiveWallpaperDim(hint, userDim)
        val colors = resolveOnWallpaperColors(hint, dim)
        if (colors.headerScrim.alpha == 0f) {
            dimmedBackgrounds(hint, dim).forEach { background ->
                val where = "with no header scrim on $background"
                assertTrue("margin $where", contrast(colors.onWallpaper, background) >= 7f)
                assertTrue("date $where", contrast(colors.onWallpaperVariant, background) >= MIN_TEXT_CONTRAST)
            }
            return
        }
        greys.forEach { pixel ->
            val background = colors.headerScrim.compositeOver(Color.Black.copy(alpha = dim).compositeOver(pixel))
            val where = "on $pixel under dim $dim and ${colors.headerScrim} for $hint"
            assertTrue("clock $where", contrast(colors.onWallpaper, background) >= MIN_LARGE_TEXT_CONTRAST)
            assertTrue("muted $where", contrast(colors.onWallpaperMuted, background) >= MIN_LARGE_TEXT_CONTRAST)
            assertTrue("date $where", contrast(colors.onWallpaperVariant, background) >= MIN_TEXT_CONTRAST)
            assertTrue("text $where", contrast(colors.onWallpaper, background) >= MIN_TEXT_CONTRAST)
        }
    }

    @Test
    fun `the header reads over any pixel of a single-colour wallpaper of any luminance`() {
        greys.forEach { grey ->
            userDims.forEach { dim ->
                assertHeaderReadsOverAnyPixel(WallpaperHint(listOf(grey), supportsDarkText = grey.red > 0.5f), dim)
            }
        }
    }

    @Test
    fun `the header reads over any pixel of a wallpaper with a dark and a lighter colour`() {
        greys.forEach { grey ->
            userDims.forEach { dim -> assertHeaderReadsOverAnyPixel(WallpaperHint(listOf(navy, grey), false), dim) }
        }
    }

    @Test
    fun `the header reads over any pixel of a wallpaper that reports no colours`() {
        userDims.forEach { dim -> assertHeaderReadsOverAnyPixel(WallpaperHint.NoColors, dim) }
    }

    @Test
    fun `the stock wallpaper's cloud gets white ink at 4_5 to 1 and more`() {
        // On the device the reported colours raised the dim only to 30 %, and the cloud stayed at 2.70:1.
        val hint = WallpaperHint(listOf(navy, Color(0xFF8A95B0)), supportsDarkText = false)
        val dim = effectiveWallpaperDim(hint, DEFAULT_DIM)
        val colors = resolveOnWallpaperColors(hint, dim)

        val cloud = colors.headerScrim.compositeOver(Color.Black.copy(alpha = dim).compositeOver(stockCloud))

        assertTrue(colors.headerScrim.alpha > 0f)
        assertTrue(contrast(colors.onWallpaper, cloud) >= 5.4f)
        assertTrue(contrast(colors.onWallpaperVariant, cloud) >= MIN_TEXT_CONTRAST)
    }

    @Test
    fun `a dark wallpaper gets no header scrim and keeps the user's dim`() {
        listOf(Color.Black, navy, Color(0xFF303040)).forEach { dark ->
            val hint = WallpaperHint(listOf(dark), supportsDarkText = false)
            userDims.forEach { dim ->
                assertEquals(dim, effectiveWallpaperDim(hint, dim), 0f)
                assertEquals(0f, resolveOnWallpaperColors(hint, dim).headerScrim.alpha, 0f)
            }
        }
    }

    @Test
    fun `a bright wallpaper with dark text gets no header scrim`() {
        val hint = WallpaperHint(listOf(Color(0xFFF5F6FA), Color(0xFFE9ECF0)), supportsDarkText = true)

        assertEquals(0f, resolveOnWallpaperColors(hint, 0f).headerScrim.alpha, 0f)
    }

    @Test
    fun `the header scrim is the opposite tone of the text`() {
        val mixedDark = resolveOnWallpaperColors(WallpaperHint(listOf(navy, stockCloud), false), dim = 0.25f)
        val mixedBright =
            resolveOnWallpaperColors(WallpaperHint(listOf(Color.White, Color(0xFF9A9A9A)), true), dim = 0f)

        assertTrue(mixedDark.onWallpaper.red > 0.9f && mixedDark.headerScrim.red < 0.1f)
        assertTrue(mixedBright.onWallpaper.red < 0.1f && mixedBright.headerScrim.red > 0.9f)
    }

    private companion object {
        const val GREY_STEP = 5
        const val DEFAULT_DIM = 0.25f
    }
}
