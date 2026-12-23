package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconAppearanceKeyTest {
    private val base = AppearanceSettings()

    @Test
    fun `choosing the original icons changes the key so shown icons are forgotten`() {
        assertNotEquals(
            IconThemeConfiguration.appearanceKey(base, WALLPAPER_STAMP),
            IconThemeConfiguration.appearanceKey(base.copy(originalIcons = true), WALLPAPER_STAMP),
        )
    }

    @Test
    fun `an unrelated appearance change keeps the key`() {
        assertEquals(
            IconThemeConfiguration.appearanceKey(base, WALLPAPER_STAMP),
            IconThemeConfiguration.appearanceKey(base.copy(font = LauncherFont.System), WALLPAPER_STAMP),
        )
    }

    private companion object {
        const val WALLPAPER_STAMP = 7
    }
}
