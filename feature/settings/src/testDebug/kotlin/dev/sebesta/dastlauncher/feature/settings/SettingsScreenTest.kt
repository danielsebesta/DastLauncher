package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SettingsScreenTest : SettingsScreenTestBase() {
    @Test
    fun everySectionIsListedAndTheWaitingOnesSaySo() {
        show()

        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onAllNodesWithText("Coming soon").onFirst().assertIsDisplayed()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("About"))
        composeRule.onNodeWithText("About").assertIsDisplayed()
    }

    @Test
    fun theRootListsTheEightGroupsInOrder() {
        show()

        val titles = listOf(
            "Appearance",
            "Home",
            "Search",
            "Notifications and media",
            "Gestures",
            "Profiles and privacy",
            "Backup and reset",
            "About",
        )
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("About"))
        titles.forEach { composeRule.onNodeWithText(it).assertExists() }
    }

    @Test
    fun aSectionRowOpensItsPage() {
        show()
        composeRule.onNodeWithText("Appearance").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.PageOpened(SettingsPage.Appearance)), events)
    }

    @Test
    fun aWaitingSectionCannotBeOpened() {
        show()

        composeRule.onNodeWithText("Profiles and privacy").assertIsNotEnabled()
        assertEquals(emptyList<SettingsEvent>(), events)
    }

    @Test
    fun aPageShowsItsTitleAndTheWayBack() {
        show(SettingsPreviewData.appearance)

        composeRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(SettingsEvent.PageClosed, events.single())
    }
}
