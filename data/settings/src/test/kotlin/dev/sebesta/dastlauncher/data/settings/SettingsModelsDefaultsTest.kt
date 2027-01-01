package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsModelsDefaultsTest {
    @Test
    fun `appearance defaults are the shipped look`() {
        val appearance = AppearanceSettings()

        assertEquals(ThemeMode.System, appearance.theme)
        assertEquals(25, appearance.homeDimPercent)
        assertEquals(AppIconShape.System, appearance.iconShape)
        assertEquals(LauncherFont.Allo, appearance.font)
        assertEquals(FontSize.Default, appearance.fontSize)
        assertFalse(appearance.originalIcons)
        assertEquals(IconTweaks(), appearance.iconTweaks)
        assertEquals(null, appearance.customFont)
        assertFalse(appearance.pitchBlack)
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
        assertEquals(80, home.blockOffsetDp)
        assertFalse(home.hideStatusBar)
        assertEquals(HomeRotation.FollowSystem, home.rotation)
        assertEquals(DastButtonSettings(), home.dastButton)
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
        assertFalse(IconTweaks(contrastPercent = 10).isNeutral)
        assertFalse(IconTweaks(invert = true).isNeutral)
    }
}
