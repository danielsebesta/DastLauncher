package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
        composeRule.onNodeWithText("App info").performClick()
        composeRule.onNodeWithText("Change default launcher").performClick()
        composeRule.onNodeWithText("Changelog").performClick()
        composeRule.onNodeWithText("Licence").performClick()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Source code"))
        composeRule.onNodeWithText("Source code").performClick()

        assertEquals(
            listOf(
                SettingsEvent.OpenAppInfoRequested,
                SettingsEvent.OpenHomeSettingsRequested,
                SettingsEvent.OpenLinkRequested(SettingsLink.Changelog),
                SettingsEvent.OpenLinkRequested(SettingsLink.Licence),
                SettingsEvent.OpenLinkRequested(SettingsLink.SourceCode),
            ),
            events,
        )
    }
}
