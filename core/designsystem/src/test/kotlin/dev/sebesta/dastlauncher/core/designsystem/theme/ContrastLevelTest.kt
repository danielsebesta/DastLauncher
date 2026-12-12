package dev.sebesta.dastlauncher.core.designsystem.theme

import android.app.UiModeManager
import androidx.activity.ComponentActivity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.contrast
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

class SeededColorSchemeContrastTest {
    @Test
    fun `high contrast separates foreground and background pairs more than standard contrast`() {
        listOf(false, true).forEach { darkTheme ->
            val standard = seededColorScheme(DefaultSeedColor, darkTheme, STANDARD_CONTRAST)
            val high = seededColorScheme(DefaultSeedColor, darkTheme, HIGH_CONTRAST)

            assertPairSeparatesMore(high, standard, { it.onSurface }, { it.surface }, darkTheme)
            assertPairSeparatesMore(high, standard, { it.onPrimary }, { it.primary }, darkTheme)
            assertPairSeparatesMore(
                high,
                standard,
                { it.onPrimaryContainer },
                { it.primaryContainer },
                darkTheme,
            )
        }
    }

    @Test
    fun `the standard level matches the generator default`() {
        val viaConstant = seededColorScheme(DefaultSeedColor, darkTheme = false, contrastLevel = STANDARD_CONTRAST)
        val viaLiteral = seededColorScheme(DefaultSeedColor, darkTheme = false, contrastLevel = 0.0)

        assertEquals(viaConstant.onSurface, viaLiteral.onSurface)
        assertEquals(viaConstant.primary, viaLiteral.primary)
        assertEquals(viaConstant.surface, viaLiteral.surface)
    }

    @Test
    fun `contrast levels are clamped to the platform range`() {
        assertEquals(1.0, clampContrastLevel(2.0), 0.0)
        assertEquals(-1.0, clampContrastLevel(-2.0), 0.0)
        assertEquals(0.0, clampContrastLevel(Double.NaN), 0.0)
        val clamped = seededColorScheme(DefaultSeedColor, darkTheme = false, contrastLevel = 2.0)
        val high = seededColorScheme(DefaultSeedColor, darkTheme = false, contrastLevel = HIGH_CONTRAST)
        assertEquals(high.onSurface, clamped.onSurface)
        assertEquals(high.primary, clamped.primary)
    }

    @Test
    fun `a missing UiModeManager reads as standard contrast`() {
        assertEquals(0.0, systemContrastLevel(null), 0.0)
    }

    private fun assertPairSeparatesMore(
        high: ColorScheme,
        standard: ColorScheme,
        foreground: (ColorScheme) -> Color,
        background: (ColorScheme) -> Color,
        darkTheme: Boolean,
    ) {
        val standardRatio = contrast(foreground(standard), background(standard))
        val highRatio = contrast(foreground(high), background(high))

        assertTrue(
            "darkTheme=$darkTheme standard=$standardRatio high=$highRatio",
            highRatio > standardRatio,
        )
    }
}

/** The seeded scheme is the only one that can read the platform contrast, so a change must reach it live. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SystemContrastLevelTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val seed = Color(0xFF2F6F8F)
    private lateinit var uiModeManager: UiModeManager
    private lateinit var scheme: ColorScheme

    private fun showSeed(darkTheme: Boolean) {
        compose.setContent {
            uiModeManager = LocalContext.current.getSystemService(UiModeManager::class.java)
            DastLauncherTheme(
                darkTheme = darkTheme,
                colorSource = ColorSource.Seed(seed),
            ) {
                scheme = MaterialTheme.colorScheme
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `a high platform contrast reaches the seeded scheme`() {
        showSeed(darkTheme = false)
        val standard = scheme

        compose.runOnUiThread { shadowOf(uiModeManager).setContrast(HIGH_CONTRAST_FLOAT) }
        compose.waitForIdle()
        val high = scheme

        val expectedHigh = seededColorScheme(seed, darkTheme = false, contrastLevel = HIGH_CONTRAST)
        assertEquals(expectedHigh.onSurface, high.onSurface)
        assertEquals(expectedHigh.primary, high.primary)
        assertTrue(contrast(high.onSurface, high.surface) > contrast(standard.onSurface, standard.surface))
    }

    @Test
    fun `a high platform contrast reaches the seeded dark scheme`() {
        showSeed(darkTheme = true)
        compose.runOnUiThread { shadowOf(uiModeManager).setContrast(HIGH_CONTRAST_FLOAT) }
        compose.waitForIdle()

        val expectedHigh = seededColorScheme(seed, darkTheme = true, contrastLevel = HIGH_CONTRAST)
        assertEquals(expectedHigh.onSurface, scheme.onSurface)
        assertEquals(expectedHigh.surface, scheme.surface)
    }
}

private const val STANDARD_CONTRAST = 0.0
private const val HIGH_CONTRAST = 1.0
private const val HIGH_CONTRAST_FLOAT = 1.0f
