package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SearchAndAboutSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theWebEngineRowOffersTheEnginesAndKeepsTheChosenOne() {
        show(SettingsPreviewData.search)

        composeRule.onNodeWithText("Seznam").assertIsDisplayed()
        composeRule.onNodeWithText("Web search engine").performClick()
        composeRule.onNodeWithText("Startpage").performClick()

        assertEquals(SettingsEvent.WebEngineSelected("startpage"), events.single())
    }

    @Test
    fun noneIsListedFirstWithItsSummaryAndCanBeSelected() {
        show(SettingsPreviewData.search)

        composeRule.onNodeWithText("Web search engine").performClick()
        composeRule.onNodeWithText("None").assertIsDisplayed()
        composeRule.onNodeWithText("Turn off web search").assertIsDisplayed()
        composeRule.onNodeWithText("None").performClick()

        assertEquals(SettingsEvent.WebEngineSelected("none"), events.single())
    }

    @Test
    fun theAboutPageShowsTheVersionAndOpensItsLinks() {
        show(SettingsPreviewData.about)

        composeRule.onNodeWithText("0.1.0").assertIsDisplayed()
        composeRule.onNodeWithText("Wallpapers").performScrollTo().performClick()
        composeRule.onNodeWithText("App info").performScrollTo().performClick()
        composeRule.onNodeWithText("License").performScrollTo()
        composeRule.onNodeWithText("License").performClick()
        composeRule.onNodeWithText("Source code").performScrollTo()
        composeRule.onNodeWithText("Source code").performClick()

        assertEquals(
            listOf(
                SettingsEvent.OpenLinkRequested(SettingsLink.Wallpapers),
                SettingsEvent.OpenAppInfoRequested,
                SettingsEvent.OpenLinkRequested(SettingsLink.Licence),
                SettingsEvent.OpenLinkRequested(SettingsLink.SourceCode),
            ),
            events,
        )
    }

    @Test
    fun theAboutPageShowsWhatIsNewAndRestartsTheLauncher() {
        show(SettingsPreviewData.about)

        composeRule.onNodeWithText("What's new").performScrollTo().performClick()
        composeRule.onNodeWithText("Restart launcher").performScrollTo().performClick()

        assertEquals(listOf(SettingsEvent.WhatsNewRequested, SettingsEvent.RestartRequested), events)
    }
}
