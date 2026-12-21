package dev.sebesta.dastlauncher.feature.search

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DuplicateResultKeysTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val wallpaper = SearchRow.Shortcut(
        shortcutId = "0|com.example.essentials|shortcut_wallpaper",
        label = "Wallpaper",
        appLabel = "Essentials",
        usageKey = null,
    )

    private fun show(state: SearchUiState) {
        composeRule.setContent { SearchPreviewTheme { SearchScreen(state = state, onEvent = {}) } }
        composeRule.waitForIdle()
    }

    private fun showTheSameShortcutTwiceInOneBlock(position: FieldPosition) {
        show(
            SearchUiState(
                text = "wa",
                fieldPosition = position,
                body = SearchBody.Results(
                    listOf(SearchBlock.Rows(SearchSource.Shortcuts, listOf(wallpaper, wallpaper.copy()))),
                ),
            ),
        )
    }

    @Test
    fun theSameShortcutTwiceInOneBlockIsShownOnceWithoutCrashing() {
        showTheSameShortcutTwiceInOneBlock(FieldPosition.Top)

        composeRule.onAllNodesWithText("Wallpaper").assertCountEquals(1)
    }

    @Test
    fun theSameShortcutTwiceIsShownOnceWithTheFieldAtTheBottom() {
        showTheSameShortcutTwiceInOneBlock(FieldPosition.Bottom)

        composeRule.onAllNodesWithText("Wallpaper").assertCountEquals(1)
    }

    @Test
    fun theSameRowInTwoBlocksIsShownOnceWithoutCrashing() {
        show(
            SearchUiState(
                text = "wa",
                body = SearchBody.Results(
                    listOf(
                        SearchBlock.Rows(SearchSource.Apps, listOf(SearchPreviewData.maps)),
                        SearchBlock.Rows(SearchSource.Shortcuts, listOf(wallpaper)),
                        SearchBlock.Rows(SearchSource.Settings, listOf(wallpaper, SearchPreviewData.maps)),
                    ),
                ),
                bestMatchKey = wallpaper.key,
            ),
        )

        composeRule.onAllNodesWithText("Wallpaper").assertCountEquals(1)
        composeRule.onAllNodesWithText("Maps").assertCountEquals(1)
    }
}
