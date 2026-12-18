package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Model defaults, theme presets, setting catalogue and the import lock-out check. */
class SettingsModelsDefaultsTest {
    @Test
    fun `appearance defaults are the shipped look`() {
        val appearance = AppearanceSettings()

        assertEquals(ThemeMode.System, appearance.theme)
        assertEquals(AccentSource.Wallpaper, appearance.accent)
        // The dim :core:datastore has always kept, not the slider's own 0.
        assertEquals(25, appearance.homeDimPercent)
        assertEquals(AppIconShape.System, appearance.iconShape)
        assertEquals(LauncherFont.Allo, appearance.font)
        assertEquals(FontSize.Default, appearance.fontSize)
        assertFalse(appearance.themedIcons)
        assertFalse(appearance.materialSymbolsDefault)
        assertEquals(UnknownAppIconFallback.Default, appearance.unknownAppIconFallback)
        assertEquals(IconTweaks(), appearance.iconTweaks)
        assertEquals(null, appearance.customFont)
        assertFalse(appearance.pitchBlack)
    }

    @Test
    fun `pitch black is exactly the pure black theme`() {
        assertTrue(AppearanceSettings(theme = ThemeMode.PureBlack).pitchBlack)
        assertFalse(AppearanceSettings(theme = ThemeMode.Dark).pitchBlack)
        assertFalse(AppearanceSettings(theme = ThemeMode.Light).pitchBlack)
    }

    @Test
    fun `home defaults keep labels rail suggestions and the button on`() {
        val home = HomeSettings()

        assertEquals(ThumbSide.Right, home.thumbSide)
        assertTrue(home.showFavouriteLabels)
        assertTrue(home.showRail)
        assertTrue(home.tickPerLetter)
        assertTrue(home.showSuggestions)
        assertFalse(home.sortWithinSectionByUsage)
        assertEquals(0, home.blockOffsetDp)
        assertFalse(home.hideStatusBar)
        assertEquals(HomeRotation.FollowSystem, home.rotation)
        assertEquals(DastButtonSettings(), home.dastButton)
        // Off by default: the flag says nothing about a space until the user turns it on.
        assertFalse(home.privateSpaceHideWhenLocked)
    }

    @Test
    fun `dast button defaults search on tap and camera on swipe up`() {
        val button = DastButtonSettings()

        assertTrue(button.enabled)
        assertEquals(DastButtonAction.Search, button.tap)
        assertEquals(DastButtonAction.Camera, button.swipeUp)
        assertFalse(button.useLogo)
    }

    @Test
    fun `icon tweaks are neutral only when nothing is reworked`() {
        assertTrue(IconTweaks().isNeutral)
        assertFalse(IconTweaks(deriveGlyph = true).isNeutral)
        assertFalse(IconTweaks(contrastPercent = 10).isNeutral)
        assertFalse(IconTweaks(invert = true).isNeutral)
    }

    @Test
    fun `every theme preset is a writable appearance inside the dim range and step`() {
        assertEquals(6, ThemePreset.entries.size)
        for (preset in ThemePreset.entries) {
            val appearance = preset.appearance
            assertTrue(preset.name, appearance.homeDimPercent in 0..AppearanceSettings.MAX_HOME_DIM_PERCENT)
            assertEquals(
                preset.name,
                0,
                appearance.homeDimPercent % AppearanceSettings.HOME_DIM_STEP_PERCENT,
            )
            assertTrue(preset.name, appearance.accent is AccentSource.Preset)
        }
        // No two presets are the same look.
        assertEquals(
            ThemePreset.entries.size,
            ThemePreset.entries.map { it.appearance }.distinct().size,
        )
    }

    @Test
    fun `midnight is the pitch black preset`() {
        assertTrue(ThemePreset.Midnight.appearance.pitchBlack)
        assertEquals(
            listOf(ThemePreset.Midnight),
            ThemePreset.entries.filter { it.appearance.pitchBlack },
        )
    }

    @Test
    fun `every setting id belongs to a section and every section has settings`() {
        assertEquals(10, SettingSection.entries.size)
        for (section in SettingSection.entries) {
            assertTrue(section.name, SettingId.entries.any { it.section == section })
        }
        assertEquals(SettingSection.ProfilesAndPrivacy, SettingId.ShowPrivateSpace.section)
        assertEquals(SettingSection.BackupAndReset, SettingId.Import.section)
    }

    @Test
    fun `no lock-out when search is bound and favourites show something`() {
        val settings = LockOutSettings(
            showIcons = true,
            showLabels = true,
            glanceSearchButton = false,
            gestures = GestureBindings.Defaults,
        )

        assertEquals(emptyList<LockOut>(), lockOuts(settings))
    }

    @Test
    fun `search unreachable is a lock-out whose way out is the glance button`() {
        val settings = LockOutSettings(
            showIcons = true,
            showLabels = false,
            glanceSearchButton = false,
            gestures = GestureBindings.AllNothing,
        )

        assertEquals(listOf(LockOut.SearchUnreachable), lockOuts(settings))
        assertEquals(SettingId.GlanceSearchButton, LockOut.SearchUnreachable.wayOut)
        // The glance button alone keeps search reachable with no binding at all.
        assertEquals(emptyList<LockOut>(), lockOuts(settings.copy(glanceSearchButton = true)))
        // One open-search binding anywhere is enough.
        assertEquals(
            emptyList<LockOut>(),
            lockOuts(
                settings.copy(
                    gestures = GestureBindings.AllNothing.copy(doubleTap = GestureAction.OpenSearch),
                ),
            ),
        )
    }

    @Test
    fun `blank favourites are a lock-out whose way out is labels`() {
        val settings = LockOutSettings(
            showIcons = false,
            showLabels = false,
            glanceSearchButton = true,
            gestures = GestureBindings.Defaults,
        )

        assertEquals(listOf(LockOut.FavouritesBlank), lockOuts(settings))
        assertEquals(SettingId.ShowLabels, LockOut.FavouritesBlank.wayOut)
        assertEquals(emptyList<LockOut>(), lockOuts(settings.copy(showIcons = true)))
        assertEquals(emptyList<LockOut>(), lockOuts(settings.copy(showLabels = true)))
    }

    @Test
    fun `both lock-outs report together search first`() {
        val settings = LockOutSettings(
            showIcons = false,
            showLabels = false,
            glanceSearchButton = false,
            gestures = GestureBindings.AllNothing,
        )

        assertEquals(
            listOf(LockOut.SearchUnreachable, LockOut.FavouritesBlank),
            lockOuts(settings),
        )
    }
}
