package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.tools.CalculationError
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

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
    fun everyBaseCopiesItsOwnDigitsAndALongPressAddsThePrefix() {
        show(SearchPreviewData.bases)
        listOf("DEC" to "255", "HEX" to "FF", "BIN" to "11111111", "OCT" to "377").forEach { (base, digits) ->
            composeRule.onNodeWithText(base).performClick()
            assertEquals(SearchEvent.ResultCopied(digits), events.last())
        }
        composeRule.onNodeWithText("HEX").performTouchInput { longClick() }

        assertEquals(SearchEvent.ResultCopied("0xFF"), events.last())
    }

    @Test
    fun aCopiedResultIsConfirmedInPlaceForAMoment() {
        show(SearchPreviewData.calculation)
        composeRule.mainClock.autoAdvance = false
        composeRule.onNodeWithText("= 230").performClick()
        composeRule.mainClock.advanceTimeBy(500)
        composeRule.onNodeWithContentDescription("Copied", useUnmergedTree = true).assertExists()
        composeRule.mainClock.advanceTimeBy(3_000)

        composeRule.onNodeWithContentDescription("Copied", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun aFailedCalculationSaysWhyAndCopiesNothing() {
        val failed = SearchRow.Calculation(CalculatorResult.Failure("5/0", CalculationError.DivisionByZero))
        show(
            SearchUiState(
                text = "5/0",
                body = SearchBody.Results(listOf(SearchBlock.Rows(SearchSource.Tools, listOf(failed)))),
            ),
        )
        composeRule.onNodeWithText("Can't divide by zero").assertIsDisplayed().assertHasNoClickAction()
    }

    @Test
    fun aHiddenAppRowIsLabelled() {
        show(SearchPreviewData.hiddenApp)
        composeRule.onNodeWithText("Notes").assert(hasStateDescription("Hidden"))
    }
}
