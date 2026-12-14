package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The field menu lists the search options and the privacy note asks before a web hand-off. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchOptionsMenuTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<SearchEvent>()

    @Test
    fun menuListsTheOptionsAndTogglesContacts() {
        composeRule.setContent {
            SearchPreviewTheme {
                SearchScreen(state = SearchUiState(), onEvent = { events += it })
            }
        }

        composeRule.onNodeWithContentDescription("Search options").assertMinTouchTargetHeight().performClick()
        composeRule.onNodeWithText("Web search engine").assertIsDisplayed()
        composeRule.onNodeWithText("Contacts").assertIsDisplayed()
        composeRule.onNodeWithText("Suggested apps").assertIsDisplayed()
        composeRule.onNodeWithText("Calculator").assertIsDisplayed()
        composeRule.onNodeWithText("Swipe up to search").assertIsDisplayed()

        composeRule.onNodeWithText("Contacts").performClick()

        val change = events.filterIsInstance<SearchEvent.MenuChange>().single()
        assertEquals(SearchEvent.MenuChange.Contacts(on = false), change)
    }

    @Test
    fun engineRowOpensTheEngineList() {
        composeRule.setContent {
            SearchPreviewTheme {
                SearchScreen(state = SearchUiState(), onEvent = { events += it })
            }
        }

        composeRule.onNodeWithContentDescription("Search options").performClick()
        composeRule.onNodeWithText("Web search engine").performClick()
        composeRule.onNodeWithText("Your browser sends the text to this engine, not DastLauncher.").assertIsDisplayed()
        composeRule.onNodeWithText("None").performClick()

        assertEquals(listOf(SearchEvent.MenuChange.Engine("none")), events.filterIsInstance<SearchEvent.MenuChange>())
    }

    @Test
    fun privacyNoteConfirmsOrCancels() {
        composeRule.setContent {
            SearchPreviewTheme {
                SearchScreen(
                    state = SearchUiState(privacyNote = WebPrivacyPrompt("duckduckgo", "cats", null)),
                    onEvent = { events += it },
                )
            }
        }

        composeRule.onNodeWithText(
            "The text you typed leaves this device. Your browser sends it to DuckDuckGo, not DastLauncher.",
        ).assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()

        assertTrue(SearchEvent.PrivacyNoteDismissed in events)
    }
}
