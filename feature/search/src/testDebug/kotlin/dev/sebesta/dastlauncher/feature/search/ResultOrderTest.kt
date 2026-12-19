package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Spec search.md rules 3 and 9: results start next to the field with the best first and grow away from it, so the
 * row Enter opens is the one nearest the field, whichever end of the screen the field sits at.
 */
@RunWith(RobolectricTestRunner::class)
internal class ResultOrderTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val state = SearchUiState(
        text = "cal",
        body = SearchBody.Results(
            listOf(
                SearchBlock.Rows(SearchSource.Apps, listOf(SearchPreviewData.maps, SearchPreviewData.calculator)),
                SearchBlock.Rows(SearchSource.Settings, listOf(SearchPreviewData.launcherSettingsRow)),
            ),
        ),
        bestMatchKey = SearchPreviewData.maps.key,
    )

    private fun topOf(position: FieldPosition): List<Float> {
        composeRule.setContent {
            SearchPreviewTheme { SearchScreen(state = state.copy(fieldPosition = position), onEvent = {}) }
        }
        return listOf("Maps", "Calculator", "DastLauncher settings").map {
            composeRule.onNodeWithText(it).fetchSemanticsNode().boundsInRoot.top
        }
    }

    @Test
    fun withTheFieldAtTheBottomTheBestMatchIsTheLowestRow() {
        val (best, second, lowerBlock) = topOf(FieldPosition.Bottom)

        assertTrue(best > second)
        assertTrue(second > lowerBlock)
    }

    @Test
    fun withTheFieldAtTheTopTheBestMatchIsTheHighestRow() {
        val (best, second, lowerBlock) = topOf(FieldPosition.Top)

        assertTrue(best < second)
        assertTrue(second < lowerBlock)
    }
}
