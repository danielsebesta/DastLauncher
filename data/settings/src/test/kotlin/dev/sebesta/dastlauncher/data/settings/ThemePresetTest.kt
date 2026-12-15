package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.AccentPreset
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The ready-made themes are only bundles of values the Appearance rows already store (parity C13). */
class ThemePresetTest {
    @Test
    fun theCatalogueHasSixUniquelyNamedThemes() {
        assertEquals(6, ThemePreset.entries.size)
        assertEquals(ThemePreset.entries.size, ThemePreset.entries.map { it.name }.toSet().size)
    }

    @Test
    fun everyPresetIsAValidAppearance() {
        ThemePreset.entries.forEach { preset ->
            val appearance = preset.appearance
            assertTrue(appearance.homeDimPercent in 0..AppearanceSettings.MAX_HOME_DIM_PERCENT)
            assertEquals(0, appearance.homeDimPercent % AppearanceSettings.HOME_DIM_STEP_PERCENT)
            assertTrue(appearance.theme in ThemeMode.entries)
            assertTrue(appearance.iconShape in AppIconShape.entries)
            assertTrue(appearance.fontSize in FontSize.entries)
            assertTrue(appearance.unknownAppIconFallback in UnknownAppIconFallback.entries)

            val accent = appearance.accent
            assertTrue(accent is AccentSource.Preset)
            if (accent is AccentSource.Preset) {
                assertNotNull(AccentPreset.named(accent.name))
            }
        }
    }
}
