package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.seedColorsAroundTheWheel
import dev.sebesta.dastlauncher.core.designsystem.theme.seededColorScheme
import dev.sebesta.dastlauncher.core.designsystem.theme.toPitchBlack
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayScrimContrastTest {
    @Test
    fun `surface text keeps 4_5 to 1 over the scrim on any wallpaper`() {
        schemes().forEach { (label, scheme) ->
            val worst = wallpapers.minOf { wallpaper ->
                val background = overlayScrimColor(scheme).compositeOver(wallpaper)
                minOf(contrast(scheme.onSurface, background), contrast(scheme.onSurfaceVariant, background))
            }
            assertTrue("$label worst=$worst", worst >= MIN_TEXT_CONTRAST)
        }
    }

    @Test
    fun `scrim alpha stays in the specified tonal range`() {
        schemes().forEach { (label, scheme) ->
            val alpha = overlayScrimColor(scheme).alpha
            assertTrue("$label alpha=$alpha", alpha in MIN_SCRIM_ALPHA..MAX_SCRIM_ALPHA)
        }
    }

    private fun schemes(): List<Pair<String, ColorScheme>> =
        (listOf(DefaultSeedColor) + seedColorsAroundTheWheel.map { it.second }).flatMap { seed ->
            val light = seededColorScheme(seed, darkTheme = false, contrastLevel = 0.0)
            val dark = seededColorScheme(seed, darkTheme = true, contrastLevel = 0.0)
            listOf("$seed light" to light, "$seed dark" to dark, "$seed pitch black" to dark.toPitchBlack())
        }

    private companion object {
        const val MIN_TEXT_CONTRAST = 4.5f
        const val MIN_SCRIM_ALPHA = 0.65f
        const val MAX_SCRIM_ALPHA = 0.78f

        val wallpapers = listOf(
            Color.Black,
            Color.White,
            Color(0xFFDCE6F2),
            Color(0xFF7C8C6A),
            Color(0xFF808080),
            Color(0xFFFF0000),
            Color(0xFF00FF00),
            Color(0xFF0000FF),
            Color(0xFFFFFF00),
            Color(0xFF00FFFF),
            Color(0xFFFF00FF),
        )
    }
}
