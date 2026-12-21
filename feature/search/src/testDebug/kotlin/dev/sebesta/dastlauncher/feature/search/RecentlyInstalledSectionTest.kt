package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.feature.search.ui.RECENTLY_INSTALLED_KEY_PREFIX
import dev.sebesta.dastlauncher.feature.search.ui.resultEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class RecentlyInstalledSectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val idleWithRecent = SearchUiState(
        body = SearchBody.Idle(
            suggestions = listOf(SearchPreviewData.messages),
            recentlyInstalled = listOf(SearchPreviewData.camera, SearchPreviewData.maps),
        ),
    )

    private var shown by mutableStateOf(idleWithRecent)

    private fun show(state: SearchUiState) {
        shown = state
        composeRule.setContent { SearchPreviewTheme { SearchScreen(state = shown, onEvent = {}) } }
        composeRule.waitForIdle()
    }

    @Test
    fun anEmptyQueryShowsTheSectionAboveTheSuggestions() {
        show(idleWithRecent)

        composeRule.onNodeWithText("Recently installed").assertIsDisplayed()
        composeRule.onNodeWithText("Camera").assertIsDisplayed()
        composeRule.onNodeWithText("Suggested apps").assertIsDisplayed()
    }

    @Test
    fun typingReplacesTheSectionWithResults() {
        show(idleWithRecent)

        shown = SearchUiState(
            text = "ca",
            body = SearchBody.Results(listOf(SearchBlock.Rows(SearchSource.Apps, listOf(SearchPreviewData.camera)))),
        )
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText("Recently installed").assertCountEquals(0)
        composeRule.onNodeWithText("Camera").assertIsDisplayed()
    }

    @Test
    fun withNothingRecentThereIsNoEmptyHeading() {
        show(SearchUiState(body = SearchBody.Idle(suggestions = listOf(SearchPreviewData.messages))))

        composeRule.onAllNodesWithText("Recently installed").assertCountEquals(0)
        composeRule.onNodeWithText("Suggested apps").assertIsDisplayed()
    }

    @Test
    fun withNothingAtAllOnlyTheHintShows() {
        show(SearchUiState(body = SearchBody.Idle()))

        composeRule.onAllNodesWithText("Recently installed").assertCountEquals(0)
        composeRule.onAllNodesWithText("Suggested apps").assertCountEquals(0)
    }

    @Test
    fun theSameAppInTheSectionAndTheSuggestionsGetsDistinctKeys() {
        val state = SearchUiState(
            body = SearchBody.Idle(
                suggestions = listOf(SearchPreviewData.maps),
                recentlyInstalled = listOf(SearchPreviewData.maps),
            ),
        )

        val keys = state.resultEntries(reverse = false).map { it.item.key }

        assertEquals(keys.size, keys.toSet().size)
        assertTrue(keys.any { it.startsWith("$RECENTLY_INSTALLED_KEY_PREFIX:") })
        show(state)
        composeRule.onAllNodesWithText("Maps").assertCountEquals(2)
    }
}
