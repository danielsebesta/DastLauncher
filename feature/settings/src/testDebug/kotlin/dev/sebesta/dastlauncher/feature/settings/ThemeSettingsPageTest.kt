package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class ThemeSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theThemePageOffersNoManualColoursOrThemes() {
        show(SettingsPreviewData.theme)

        composeRule.onNodeWithText("Accent source").assertDoesNotExist()
        composeRule.onNodeWithText("Themes").assertDoesNotExist()
    }

    @Test
    fun theThemeRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.theme)
        composeRule.onNode(hasText("Theme") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Light").performClick()

        assertEquals(SettingsEvent.ThemeSelected(ThemeMode.Light), events.single())
    }

    @Test
    fun theBlackBackgroundRowTogglesAtOnce() {
        show(SettingsPreviewData.theme)
        composeRule.onNodeWithText("Pure black").performClick()

        assertEquals(SettingsEvent.PitchBlackChanged(on = false), events.single())
    }

    @Test
    fun theBlackBackgroundRowRestsWhileTheThemeIsLight() {
        show(SettingsPreviewData.theme.copy(appearance = AppearanceSettings(theme = ThemeMode.Light)))

        composeRule.onNode(hasText("Pure black") and hasClickAction()).assertIsNotEnabled()
    }

    @Test
    fun theWallpaperDimSliderShowsItsValue() {
        show(SettingsPreviewData.theme)

        composeRule.onNode(
            hasContentDescription("Wallpaper dim") and saying("30%"),
        ).performScrollTo().assertIsDisplayed()
    }

    private fun saying(value: String) = SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value)
}
