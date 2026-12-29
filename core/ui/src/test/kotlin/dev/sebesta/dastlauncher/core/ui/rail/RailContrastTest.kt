package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.overlayScrimColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RailContrastTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedLettersMeetTextContrastOnTheListOverLightAndDarkWallpapers() {
        val sources = listOf(ColorSource.Wallpaper, ColorSource.Seed(Color.Yellow), ColorSource.Seed(Color.Blue))
        val themes = sources.flatMap { source -> listOf(false to source, true to source) }
        compose.setContent {
            for ((dark, source) in themes) {
                DastLauncherTheme(darkTheme = dark, colorSource = source) {
                    val paint = rememberRailPaint(pitch = 48f, backdrop = Backdrop.Surface)
                    val scrim = overlayScrimColor(MaterialTheme.colorScheme)
                    assertReadable(paint.accent, scrim.compositeOver(Color.Black))
                    assertReadable(paint.accent, scrim.compositeOver(Color.White))
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun aLightAccentThatDisappearsOnTheListFallsBackToTheTextRole() {
        val scheme = lightColorScheme(primary = Color.White, onPrimaryContainer = Color.Yellow)
        assertEquals(scheme.onSurface, scheme.railAccent())
    }

    private fun assertReadable(accent: Color, background: Color) {
        val text = accent.compositeOver(background).luminance()
        val surface = background.luminance()
        val ratio = (maxOf(text, surface) + 0.05f) / (minOf(text, surface) + 0.05f)
        assertTrue("accent=$accent background=$background ratio=$ratio", ratio >= 4.5f)
    }
}
