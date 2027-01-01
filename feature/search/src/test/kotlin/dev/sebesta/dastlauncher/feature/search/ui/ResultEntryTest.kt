package dev.sebesta.dastlauncher.feature.search.ui

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class ResultEntryTest {
    private val apps = SearchPreviewData.results.copy(filters = listOf(SearchSource.Apps), selectedFilter = null)

    private fun SearchUiState.hasFilterChips() = resultEntries(reverse = false).any { it.item is ResultItem.Filters }

    @Test
    fun `one source without a selected filter has no filter chips`() {
        assertFalse(apps.hasFilterChips())
    }

    @Test
    fun `one source keeps its chips while its filter is selected, so All stays reachable`() {
        assertTrue(apps.copy(selectedFilter = SearchSource.Apps).hasFilterChips())
    }

    @Test
    fun `two sources have filter chips`() {
        assertTrue(apps.copy(filters = listOf(SearchSource.Apps, SearchSource.Contacts)).hasFilterChips())
    }
}
