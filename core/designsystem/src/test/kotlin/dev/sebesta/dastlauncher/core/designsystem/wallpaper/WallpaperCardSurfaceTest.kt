package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.seededColorScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperCardSurfaceTest {
    @Test
    fun `text on a wallpaper card is legible on any wallpaper`() {
        listOf(false, true).forEach { darkTheme ->
            val scheme = seededColorScheme(seed = DefaultSeedColor, darkTheme = darkTheme, contrastLevel = 0.0)

            assertEquals("dark=$darkTheme", 1f, scheme.surfaceContainer.alpha)
            listOf(scheme.onSurface, scheme.onSurfaceVariant).forEach { text ->
                val ratio = contrast(text, scheme.surfaceContainer)
                assertTrue("dark=$darkTheme ratio=$ratio", ratio >= MIN_TEXT_CONTRAST)
            }
        }
    }
}
