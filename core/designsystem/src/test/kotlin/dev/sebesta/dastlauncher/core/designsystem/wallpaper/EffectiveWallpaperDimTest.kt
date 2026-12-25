package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EffectiveWallpaperDimTest {
    private val greys = (0..255 step GREY_STEP).map { Color(it, it, it) }
    private val navy = Color(0xFF10101C)
    private val stockCloud = Color(0xFFDDE1EC)
    private val userDims = listOf(0f, 0.25f, 0.5f)

    private fun assertLargeTextReads(hint: WallpaperHint, userDim: Float) {
        val dim = effectiveWallpaperDim(hint, userDim)
        val colors = resolveOnWallpaperColors(hint, dim)
        dimmedBackgrounds(hint, dim).forEach { background ->
            val ink = contrast(colors.onWallpaper, background)
            val muted = contrast(colors.onWallpaperMuted, background)
            assertTrue("ink $ink on $background at dim $dim", ink >= MIN_LARGE_TEXT_CONTRAST)
            assertTrue("muted $muted on $background at dim $dim", muted >= MIN_LARGE_TEXT_CONTRAST)
        }
    }

    @Test
    fun `large text keeps 3 to 1 over a single-colour wallpaper of any luminance`() {
        greys.forEach { grey ->
            userDims.forEach { dim ->
                assertLargeTextReads(WallpaperHint(listOf(grey), supportsDarkText = grey.red > 0.5f), dim)
            }
        }
    }

    @Test
    fun `large text keeps 3 to 1 over any colour beside a dark one`() {
        greys.forEach { grey ->
            userDims.forEach { dim -> assertLargeTextReads(WallpaperHint(listOf(navy, grey), false), dim) }
        }
    }

    @Test
    fun `the stock wallpaper's light cloud raises the default dim just enough`() {
        val hint = WallpaperHint(listOf(navy, stockCloud), supportsDarkText = false)

        val dim = effectiveWallpaperDim(hint, DEFAULT_DIM)
        val colors = resolveOnWallpaperColors(hint, dim)
        val cloud = Color.Black.copy(alpha = dim).compositeOver(stockCloud)

        assertEquals(0.39f, dim, 0.011f)
        assertTrue(contrast(colors.onWallpaper, cloud) >= 3.4f)
        assertTrue(contrast(colors.onWallpaperMuted, cloud) >= MIN_LARGE_TEXT_CONTRAST)
        assertTrue(!largeTextReads(hint, dim - 0.01f))
    }

    @Test
    fun `vivid colours without the dark text hint raise the dim until light text reads`() {
        val hint = WallpaperHint(
            colors = listOf(Color(0xFFF1B328), Color(0xFFE08A32), Color(0xFFF0D34E)),
            supportsDarkText = false,
        )

        assertEquals(0.36f, effectiveWallpaperDim(hint, DEFAULT_DIM), 0.011f)
        userDims.forEach { dim -> assertLargeTextReads(hint, dim) }
    }

    @Test
    fun `a dark wallpaper keeps the user's dim and the quiet muted tone`() {
        listOf(Color.Black, navy, Color(0xFF404040)).forEach { dark ->
            val hint = WallpaperHint(listOf(dark), supportsDarkText = false)
            userDims.forEach { dim ->
                assertEquals(dim, effectiveWallpaperDim(hint, dim), 0f)
            }
            val colors = resolveOnWallpaperColors(hint, DEFAULT_DIM)
            assertEquals(0.7f, colors.onWallpaperMuted.alpha, 0.005f)
        }
    }

    @Test
    fun `a bright wallpaper with dark text keeps the user's dim`() {
        val hint = WallpaperHint(listOf(Color(0xFFF5F6FA), Color(0xFFD9DCE0)), supportsDarkText = true)

        assertEquals(DEFAULT_DIM, effectiveWallpaperDim(hint, DEFAULT_DIM), 0f)
        assertTrue(resolveOnWallpaperColors(hint, DEFAULT_DIM).onWallpaper.red < 0.2f)
    }

    @Test
    fun `a wallpaper that reports no colours keeps the user's dim`() {
        assertEquals(DEFAULT_DIM, effectiveWallpaperDim(WallpaperHint.NoColors, DEFAULT_DIM), 0f)
    }

    private companion object {
        const val GREY_STEP = 5
        const val DEFAULT_DIM = 0.25f
    }
}
