package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.contrast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A themed icon plate, the Dast Button and the search button sit on an accent container: in the dark theme the
 * container is dark and its content light, in the light theme the other way round, and the content keeps the 4.5:1 of
 * customisation spec rule 17 (above the 3:1 a glyph needs) for the default seed and every preset.
 */
class ContainerContrastTest {
    private val seeds = listOf("Default" to DefaultSeedColor) + AccentPreset.entries.map { it.name to it.seed }

    @Test
    fun `seeded containers are tonal and legible in both themes`() {
        seeds.forEach { (name, seed) ->
            listOf(false, true).forEach { darkTheme ->
                assertTonalPairs("$name dark=$darkTheme", seededColorScheme(seed, darkTheme, STANDARD), darkTheme)
            }
        }
    }

    @Test
    fun `a 2025 platform scheme gets tonal containers back in both themes`() {
        seeds.forEach { (name, seed) ->
            listOf(false, true).forEach { darkTheme ->
                val platform = platformLikeScheme(seed, darkTheme)
                val fixed = platform.withTonalContainers(tonesOf(platform), darkTheme)

                assertTonalPairs("$name dark=$darkTheme", fixed, darkTheme)
                val expectedTone = if (darkTheme) DARK_CONTAINER_TONE else LIGHT_CONTAINER_TONE
                assertEquals("$name dark=$darkTheme", expectedTone, toneOf(fixed.primaryContainer), TONE_TOLERANCE)
                assertEquals("$name dark=$darkTheme", expectedTone, toneOf(fixed.secondaryContainer), TONE_TOLERANCE)
            }
        }
    }

    @Test
    fun `only the container roles change`() {
        val platform = platformLikeScheme(DefaultSeedColor, darkTheme = true)
        val fixed = platform.withTonalContainers(tonesOf(platform), darkTheme = true)

        assertEquals(platform.primary, fixed.primary)
        assertEquals(platform.onPrimary, fixed.onPrimary)
        assertEquals(platform.surface, fixed.surface)
        assertEquals(platform.surfaceContainerHigh, fixed.surfaceContainerHigh)
        assertEquals(platform.error, fixed.error)
    }

    private fun assertTonalPairs(label: String, scheme: ColorScheme, darkTheme: Boolean) {
        listOf(
            "primary" to (scheme.primaryContainer to scheme.onPrimaryContainer),
            "secondary" to (scheme.secondaryContainer to scheme.onSecondaryContainer),
            "tertiary" to (scheme.tertiaryContainer to scheme.onTertiaryContainer),
        ).forEach { (role, pair) ->
            val (container, content) = pair
            val ratio = contrast(content, container)
            assertTrue("$label $role ratio=$ratio", ratio >= MIN_CONTRAST)
            val contentIsLighter = content.luminance() > container.luminance()
            assertEquals("$label $role: a dark container carries light content", darkTheme, contentIsLighter)
        }
    }

    /** What the platform hands out from API 36: the 2025 spec, whose dark containers are bright with black content. */
    private fun platformLikeScheme(seed: Color, darkTheme: Boolean): ColorScheme = dynamicColorScheme(
        seedColor = seed,
        isDark = darkTheme,
        style = PaletteStyle.TonalSpot,
        contrastLevel = STANDARD,
        specVersion = ColorSpec.SpecVersion.SPEC_2025,
    )

    /** The platform's accent shades 700 and 100, rebuilt from the hue and chroma of each accent role. */
    private fun tonesOf(scheme: ColorScheme): ContainerTones = ContainerTones(
        primary30 = atTone(scheme.primary, DARK_CONTAINER_TONE),
        primary90 = atTone(scheme.primary, LIGHT_CONTAINER_TONE),
        secondary30 = atTone(scheme.secondary, DARK_CONTAINER_TONE),
        secondary90 = atTone(scheme.secondary, LIGHT_CONTAINER_TONE),
        tertiary30 = atTone(scheme.tertiary, DARK_CONTAINER_TONE),
        tertiary90 = atTone(scheme.tertiary, LIGHT_CONTAINER_TONE),
    )

    private fun atTone(colour: Color, tone: Double): Color {
        val hct = Hct.fromInt(colour.toArgb())
        return Color(Hct.from(hct.hue, hct.chroma, tone).toInt())
    }

    private fun toneOf(colour: Color): Double = Hct.fromInt(colour.toArgb()).tone
}

private const val STANDARD = 0.0
private const val MIN_CONTRAST = 4.5f
private const val DARK_CONTAINER_TONE = 30.0
private const val LIGHT_CONTAINER_TONE = 90.0
private const val TONE_TOLERANCE = 1.0
