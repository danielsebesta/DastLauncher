package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.core.testing.assertMinTouchTargetHeight
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The keyboard button is shown only while the IME is closed, and a tap returns focus to the field. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchKeyboardButtonTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun shownWhenTheImeIsClosed() {
        show(imeVisible = false)
        composeRule.onNodeWithContentDescription("Show keyboard").assertIsDisplayed().assertMinTouchTargetHeight()
    }

    @Test
    fun hiddenWhenTheImeIsOpen() {
        show(imeVisible = true)
        composeRule.onAllNodesWithContentDescription("Show keyboard").assertCountEquals(0)
    }

    @Test
    fun aTapFocusesTheField() {
        show(imeVisible = false)
        composeRule.onNodeWithContentDescription("Show keyboard").performClick()
        composeRule.onNode(hasSetTextAction()).assertIsFocused()
    }

    private fun show(imeVisible: Boolean) {
        composeRule.setContent {
            SearchPreviewTheme {
                SearchScreen(state = SearchPreviewData.empty, onEvent = {}, imeVisible = imeVisible)
            }
        }
    }
}
