package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.WALLPAPER_CARD_CONTAINER_ALPHA
import dev.sebesta.dastlauncher.core.designsystem.theme.seededColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperCardSurfaceTest {
    @Test
    fun `wallpaper card alpha is 80 percent`() {
        assertEquals(0.80f, WALLPAPER_CARD_CONTAINER_ALPHA, 0.001f)
    }

    @Test
    fun `onSurface pairs meet 4_5 contrast over translucent card on extreme wallpapers`() {
        val wallpapers = listOf(Color.Black, Color.White)
        listOf(false, true).forEach { darkTheme ->
            val scheme = seededColorScheme(seed = DefaultSeedColor, darkTheme = darkTheme, contrastLevel = 0.0)
            val cardFill = scheme.surfaceContainer.copy(alpha = WALLPAPER_CARD_CONTAINER_ALPHA)
            wallpapers.forEach { wallpaper ->
                val composited = cardFill.compositeOver(wallpaper)
                assertTrue(
                    "onSurface contrast failed for darkTheme=$darkTheme over $wallpaper",
                    contrast(scheme.onSurface, composited) >= MIN_TEXT_CONTRAST,
                )
                assertTrue(
                    "onSurfaceVariant contrast failed for darkTheme=$darkTheme over $wallpaper",
                    contrast(scheme.onSurfaceVariant, composited) >= MIN_TEXT_CONTRAST,
                )
            }
        }
    }
}
