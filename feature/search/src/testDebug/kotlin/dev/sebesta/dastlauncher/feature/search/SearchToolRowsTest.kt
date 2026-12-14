package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** The calculator and conversion rows: what they show and what a tap copies. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class SearchToolRowsTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val events = mutableListOf<SearchEvent>()

    private fun show(state: SearchUiState) {
        composeRule.setContent { SearchPreviewTheme { SearchScreen(state = state, onEvent = { events += it }) } }
    }

    @Test
    fun aCalculatorRowCopiesItsResult() {
        show(SearchPreviewData.calculation)
        composeRule.onNodeWithText("= 230").performClick()

        assertTrue(SearchEvent.ResultCopied("230") in events)
    }

    @Test
    fun aConversionRowEchoesTheInputAndCopiesItsNumber() {
        show(SearchPreviewData.conversion)
        composeRule.onNodeWithText("5 km").assertIsDisplayed()
        composeRule.onNodeWithText("= 3.10686 mi").performClick()

        assertTrue(SearchEvent.ResultCopied("3.10686") in events)
    }

    @Test
    fun aTimeZoneRowCopiesItsTime() {
        show(SearchPreviewData.timeZone)
        composeRule.onNodeWithText("= 07:00 (+1 day)").assertIsDisplayed().performClick()

        assertTrue(SearchEvent.ResultCopied("07:00") in events)
    }

    @Test
    fun aHiddenAppRowIsLabelled() {
        show(SearchPreviewData.hiddenApp)
        composeRule.onNodeWithText("Notes").assert(hasStateDescription("Hidden"))
    }
}
