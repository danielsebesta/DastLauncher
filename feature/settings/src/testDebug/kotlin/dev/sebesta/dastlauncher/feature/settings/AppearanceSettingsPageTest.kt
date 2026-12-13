package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class AppearanceSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theThemeRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.appearance)
        composeRule.onNode(hasText("Theme") and hasClickAction()).performClick()
        composeRule.onNodeWithText("Light").performClick()

        assertEquals(SettingsEvent.ThemeSelected(ThemeMode.Light), events.single())
    }

    @Test
    fun theBlackBackgroundRowTogglesAtOnce() {
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Black background in dark theme").performClick()

        assertEquals(SettingsEvent.PitchBlackChanged(on = false), events.single())
    }

    @Test
    fun theAccentSourceRowOffersWallpaperPresetAndCustom() {
        show(SettingsPreviewData.root.copy(page = SettingsPage.Appearance))
        composeRule.onNodeWithText("Accent source").performClick()
        composeRule.onNodeWithText("Preset").performClick()

        assertEquals(SettingsEvent.AccentChanged(AccentSource.Preset("Blue")), events.single())
    }

    @Test
    fun aPresetAccentOffersItsEightNamedSwatches() {
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Preset accent").performClick()

        composeRule.onNodeWithText("Violet").assertExists()
        composeRule.onNodeWithText("Rose").performClick()

        assertEquals(SettingsEvent.AccentChanged(AccentSource.Preset("Rose")), events.single())
    }

    @Test
    fun aCustomAccentIsSavedFromSixHexDigits() {
        show(SettingsPreviewData.appearance.copy(appearance = AppearanceSettings(accent = AccentSource.Custom(RED))))
        composeRule.onNodeWithText("Custom accent").performClick()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("1E88E5")
        composeRule.onNodeWithText("Save").performClick()

        assertEquals(SettingsEvent.AccentChanged(AccentSource.Custom(0xFF1E88E5.toInt())), events.single())
    }

    @Test
    fun aCustomAccentThatIsNotSixHexDigitsShowsAnErrorAndSavesNothing() {
        show(SettingsPreviewData.appearance.copy(appearance = AppearanceSettings(accent = AccentSource.Custom(RED))))
        composeRule.onNodeWithText("Custom accent").performClick()
        composeRule.onNode(hasSetTextAction()).performTextReplacement("12345")
        composeRule.onNodeWithText("Save").performClick()

        composeRule.onNodeWithText("Enter six hex digits, for example 1E88E5").assertIsDisplayed()
        assertEquals(emptyList<SettingsEvent>(), events)
    }

    @Test
    fun theIconShapeRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.appearance)
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Icon shape"))
        composeRule.onNodeWithText("Icon shape").performClick()
        composeRule.onNodeWithText("Squircle").performClick()

        assertEquals(SettingsEvent.IconShapeSelected(AppIconShape.Squircle), events.single())
    }

    @Test
    fun theSystemFontRowTogglesAtOnce() {
        show(SettingsPreviewData.appearance)
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("System font"))
        composeRule.onNodeWithText("System font").performClick()

        assertEquals(SettingsEvent.SystemFontChanged(on = true), events.single())
    }

    @Test
    fun appearanceGroupsAndIconPackRowOpenThePicker() {
        show(SettingsPreviewData.appearance)

        composeRule.onNode(hasText("Theme") and hasClickAction()).assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Text and icons"))
        composeRule.onNodeWithText("Text and icons").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Icon pack"))
        composeRule.onNodeWithText("Icon pack").performClick()

        assertEquals(SettingsEvent.PageOpened(SettingsPage.IconPacks), events.single())
    }

    @Test
    fun theWallpaperDimSliderShowsItsValue() {
        show(SettingsPreviewData.appearance)

        composeRule.onNodeWithText("30 %").assertIsDisplayed()
    }

    private companion object {
        const val RED = 0xFFE53935.toInt()
    }
}
