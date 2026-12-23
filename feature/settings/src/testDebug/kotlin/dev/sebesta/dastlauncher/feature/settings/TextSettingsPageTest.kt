package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class TextSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theFontRowOffersBothBundledFamiliesSystemAndThePickedFile() {
        show(SettingsPreviewData.text)
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onAllNodesWithText("Allo").onFirst().assertIsDisplayed()
        composeRule.onNodeWithText("Plus Jakarta Sans").assertIsDisplayed()
        composeRule.onNodeWithText("System font").assertIsDisplayed()
        composeRule.onNodeWithText("Plus Jakarta Sans").performClick()

        assertEquals(SettingsEvent.FontSelected(LauncherFont.PlusJakartaSans), events.single())
    }

    @Test
    fun theSystemFontChoiceIsSentAsItsFamily() {
        show(SettingsPreviewData.text)
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onNodeWithText("System font").performClick()

        assertEquals(SettingsEvent.FontSelected(LauncherFont.System), events.single())
    }

    @Test
    fun theFontRowAddFileRequestsThePicker() {
        show(SettingsPreviewData.text)
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onNodeWithText("Add font file").performClick()

        assertEquals(SettingsEvent.FontFilePickRequested, events.single())
    }

    @Test
    fun theFontRowWithACustomFontOffersRemovingIt() {
        show(
            SettingsPreviewData.text.copy(
                appearance = AppearanceSettings(customFont = CustomFont("font-1", "Inter")),
            ),
        )
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Inter").assertIsDisplayed()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onAllNodesWithText("Inter").assertCountEquals(2)
        composeRule.onNodeWithText("Remove font file").performClick()

        assertEquals(SettingsEvent.CustomFontRemoved, events.single())
    }

    @Test
    fun theFontSizeRowOffersTheFourSteps() {
        show(SettingsPreviewData.text)
        composeRule.onNodeWithText("Font size").performScrollTo()
        composeRule.onNodeWithText("Font size").performClick()

        composeRule.onNodeWithText("Larger").performClick()

        assertEquals(SettingsEvent.FontSizeSelected(FontSize.Larger), events.single())
    }

    @Test
    fun theFontSizeRowShowsTheCurrentStepAndALivePreview() {
        show(
            SettingsPreviewData.text.copy(
                appearance = AppearanceSettings(fontSize = FontSize.Small),
            ),
        )
        composeRule.onNodeWithText("Font size").performScrollTo()

        composeRule.onNodeWithText("Small").assertIsDisplayed()
        composeRule.onAllNodesWithText("The quick brown fox jumps over the lazy dog").onFirst().assertIsDisplayed()
    }
}
