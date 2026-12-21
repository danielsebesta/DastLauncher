package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.abs

internal class AppearanceSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theAppearancePageOffersNoManualColoursOrThemes() {
        show(SettingsPreviewData.appearance)

        composeRule.onNodeWithText("Accent source").assertDoesNotExist()
        composeRule.onNodeWithText("Themes").assertDoesNotExist()
    }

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
        composeRule.onNodeWithText("Pure black dark theme").performClick()

        assertEquals(SettingsEvent.PitchBlackChanged(on = false), events.single())
    }

    @Test
    fun theIconShapeRowAppliesTheChoiceItOffers() {
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Icon shape").performScrollTo()
        composeRule.onNodeWithText("Icon shape").performClick()
        val steps = AppIconShape.Squircle.ordinal - SettingsPreviewData.appearance.appearance.iconShape.ordinal
        val arrow = if (steps >= 0) "Next shape" else "Previous shape"
        repeat(abs(steps)) { composeRule.onNodeWithContentDescription(arrow).performClick() }
        composeRule.onNodeWithText("Squircle").assertIsDisplayed()
        composeRule.onNodeWithText("Apply").performClick()

        assertEquals(SettingsEvent.IconShapeSelected(AppIconShape.Squircle), events.single())
    }

    @Test
    fun theFontRowOffersBothBundledFamiliesSystemAndThePickedFile() {
        show(SettingsPreviewData.appearance)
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
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onNodeWithText("System font").performClick()

        assertEquals(SettingsEvent.FontSelected(LauncherFont.System), events.single())
    }

    @Test
    fun theFontRowAddFileRequestsThePicker() {
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Font").performScrollTo()
        composeRule.onNodeWithText("Font").performClick()

        composeRule.onNodeWithText("Add font file").performClick()

        assertEquals(SettingsEvent.FontFilePickRequested, events.single())
    }

    @Test
    fun theFontRowWithACustomFontOffersRemovingIt() {
        show(
            SettingsPreviewData.appearance.copy(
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
        show(SettingsPreviewData.appearance)
        composeRule.onNodeWithText("Font size").performScrollTo()
        composeRule.onNodeWithText("Font size").performClick()

        composeRule.onNodeWithText("Larger").performClick()

        assertEquals(SettingsEvent.FontSizeSelected(FontSize.Larger), events.single())
    }

    @Test
    fun theFontSizeRowShowsTheCurrentStepAndALivePreview() {
        show(
            SettingsPreviewData.appearance.copy(
                appearance = AppearanceSettings(fontSize = FontSize.Small),
            ),
        )
        composeRule.onNodeWithText("Font size").performScrollTo()

        composeRule.onNodeWithText("Small").assertIsDisplayed()
        composeRule.onAllNodesWithText("The quick brown fox jumps over the lazy dog").onFirst().assertIsDisplayed()
    }

    @Test
    fun appearanceGroupsAndIconPackRowOpenThePicker() {
        show(SettingsPreviewData.appearance)

        composeRule.onNode(hasText("Theme") and hasClickAction()).assertIsDisplayed()
        composeRule.onNodeWithText("Text and icons").performScrollTo()
        composeRule.onNodeWithText("Text and icons").assertIsDisplayed()
        composeRule.onNodeWithText("Icon pack").performScrollTo()
        composeRule.onNodeWithText("Icon pack").performClick()

        assertEquals(SettingsEvent.PageOpened(SettingsPage.IconPacks), events.single())
    }

    @Test
    fun theWallpaperDimSliderShowsItsValue() {
        show(SettingsPreviewData.appearance)

        composeRule.onNodeWithText("30%").assertIsDisplayed()
    }
}
