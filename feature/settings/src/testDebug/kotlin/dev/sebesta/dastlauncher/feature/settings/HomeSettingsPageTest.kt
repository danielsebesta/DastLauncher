package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import org.junit.Assert.assertEquals
import org.junit.Test

internal class HomeSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theHomeSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Show favourite names").performClick()
        composeRule.onNodeWithText("Show the rail").performClick()
        composeRule.onNodeWithText("Tick on every letter").performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowFavouriteLabelsChanged(on = true),
                SettingsEvent.ShowRailChanged(on = false),
                SettingsEvent.TickPerLetterChanged(on = false),
            ),
            events,
        )
    }

    @Test
    fun theSuggestionAndUsageSortSwitchesToggleAtOnce() {
        show(SettingsPreviewData.home)

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Suggested apps"))
        composeRule.onNodeWithText("Suggested apps").performClick()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Sort each letter by usage"))
        composeRule.onNodeWithText("Sort each letter by usage").performClick()

        assertEquals(
            listOf<SettingsEvent>(
                SettingsEvent.ShowSuggestionsChanged(on = false),
                SettingsEvent.SortWithinSectionByUsageChanged(on = true),
            ),
            events,
        )
    }

    @Test
    fun theHomePageStatesTheRoleAndOffersTheThumbSide() {
        show(SettingsPreviewData.home)

        composeRule.onNodeWithText("DastLauncher is not your home screen").assertIsDisplayed()
        composeRule.onNodeWithText("Thumb side").performClick()
        composeRule.onAllNodesWithText("Right").onFirst().performClick()

        assertEquals(SettingsEvent.ThumbSideSelected(ThumbSide.Right), events.single())
    }

    @Test
    fun theHomeScreenAppRowAsksTheHostForTheSystemPage() {
        show(SettingsPreviewData.home)
        composeRule.onNodeWithText("Home screen app").performClick()

        assertEquals(SettingsEvent.OpenHomeSettingsRequested, events.single())
    }
}
