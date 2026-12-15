package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.UnknownAppIconFallback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconAppearanceKeyTest {
    private val base = AppearanceSettings()

    @Test
    fun `turning the material symbols default on changes the key so shown icons are forgotten`() {
        assertNotEquals(
            IconThemeConfiguration.appearanceKey(base, WALLPAPER_STAMP),
            IconThemeConfiguration.appearanceKey(base.copy(materialSymbolsDefault = true), WALLPAPER_STAMP),
        )
    }

    @Test
    fun `themed icons and the symbols default do not collide`() {
        assertNotEquals(
            IconThemeConfiguration.appearanceKey(base.copy(themedIcons = true), WALLPAPER_STAMP),
            IconThemeConfiguration.appearanceKey(base.copy(materialSymbolsDefault = true), WALLPAPER_STAMP),
        )
    }

    @Test
    fun `unknown app ring mode changes the appearance key`() {
        assertNotEquals(
            IconThemeConfiguration.appearanceKey(base.copy(materialSymbolsDefault = true), WALLPAPER_STAMP),
            IconThemeConfiguration.appearanceKey(
                base.copy(
                    materialSymbolsDefault = true,
                    unknownAppIconFallback = UnknownAppIconFallback.Ring,
                ),
                WALLPAPER_STAMP,
            ),
        )
    }

    @Test
    fun `every unknown app fallback gives a different key`() {
        val keys = UnknownAppIconFallback.entries.map { fallback ->
            IconThemeConfiguration.appearanceKey(
                base.copy(materialSymbolsDefault = true, unknownAppIconFallback = fallback),
                WALLPAPER_STAMP,
            )
        }
        assertEquals(keys.size, keys.toSet().size)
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
