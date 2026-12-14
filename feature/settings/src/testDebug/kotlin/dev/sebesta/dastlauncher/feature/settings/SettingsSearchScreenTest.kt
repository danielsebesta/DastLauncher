package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Test

internal class SettingsSearchScreenTest : SettingsScreenTestBase() {
    @Test
    fun typingSendsTheQuery() {
        show()

        composeRule.onNode(hasSetTextAction()).performTextInput("dark")
        composeRule.waitForIdle()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.SearchQueryChanged("dark")), events)
    }

    @Test
    fun aResultShowsItsPagePathAndOpens() {
        show(SettingsPreviewData.searchResults)

        composeRule.onAllNodesWithText("Appearance › Icon pack").assertCountEquals(2)
        composeRule.onNodeWithText("Icon shape").performClick()

        assertEquals(SettingsEvent.SearchResultOpened(SearchableSetting.IconShape), events.single())
    }

    @Test
    fun noResultsSaysSoWithTheQuery() {
        show(SettingsPreviewData.searchNoResults)

        composeRule.onNodeWithText("No settings match").assertIsDisplayed()
        composeRule.onNodeWithText("Appearance").assertDoesNotExist()
    }

    @Test
    fun theClearButtonEmptiesTheField() {
        show(SettingsPreviewData.searchNoResults)

        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.waitForIdle()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.SearchQueryChanged("")), events)
    }

    @Test
    fun aHighlightedRowIsScrolledIntoViewAndThenLetGo() {
        show(SettingsPreviewData.gestures.copy(highlight = SearchableSetting.ResetGestures))

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("setting:ResetGestures").assertIsDisplayed()
        composeRule.mainClock.advanceTimeBy(Durations.RowHighlight.inWholeMilliseconds * 2)
        composeRule.waitForIdle()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.HighlightShown), events)
    }
}
