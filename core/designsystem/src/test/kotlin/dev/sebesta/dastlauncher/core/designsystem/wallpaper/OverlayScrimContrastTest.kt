package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.seededColorScheme
import dev.sebesta.dastlauncher.core.designsystem.theme.toPitchBlack
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks surface text against worst-case wallpaper colors for every shipped theme seed and overlay mode. */
class OverlayScrimContrastTest {
    @Test
    fun `surface text keeps 4_5 to 1 over the scrim on any wallpaper`() {
        schemes().forEach { (label, scheme) ->
            listOf(true, false).forEach { blurred ->
                val worst = wallpapers.minOf { wallpaper ->
                    minOf(
                        contrast(scheme.onSurface, overlayScrimColor(scheme, blurred).compositeOver(wallpaper)),
                        contrast(
                            scheme.onSurfaceVariant,
                            overlayScrimColor(scheme, blurred).compositeOver(wallpaper),
                        ),
                    )
                }
                assertTrue("$label blurred=$blurred worst=$worst", worst >= MIN_TEXT_CONTRAST)
            }
        }
    }

    @Test
    fun `scrim alpha stays in the specified tonal range`() {
        schemes().forEach { (label, scheme) ->
            listOf(true, false).forEach { blurred ->
                val alpha = overlayScrimColor(scheme, blurred).alpha
                assertTrue("$label blurred=$blurred alpha=$alpha", alpha in MIN_SCRIM_ALPHA..MAX_SCRIM_ALPHA)
            }
        }
    }

    @Test
    fun `no blur uses a stronger scrim`() {
        schemes().forEach { (label, scheme) ->
            assertTrue(label, overlayScrimColor(scheme, blurred = false).alpha > overlayScrimColor(scheme, true).alpha)
        }
    }

    private fun schemes(): List<Pair<String, ColorScheme>> =
        (listOf(DefaultSeedColor) + AccentPreset.entries.map { it.seed }).flatMap { seed ->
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
