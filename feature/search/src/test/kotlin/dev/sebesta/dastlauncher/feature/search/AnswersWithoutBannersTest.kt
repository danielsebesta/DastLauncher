package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.search.ResultBlock
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionLine
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import org.junit.Assert.assertEquals
import org.junit.Test

class AnswersWithoutBannersTest {
    private fun sourcesFor(text: String, hasTarget: Boolean): List<Pair<SearchSource, Boolean>> {
        val conversion = ConversionResult("15 km", listOf(ConversionLine("9.32057", "mi")), hasTarget)
        val response = SearchResponse(
            text = text,
            blocks = listOf(ResultBlock(SearchSource.Tools, listOf(ToolResult.Conversion(conversion)))),
            chips = emptyList(),
            bestMatch = null,
            isBestMatchFinal = true,
            isComplete = true,
        )
        val mapped = SearchResponseMapper(AppIndex.Loading.copy(status = AppIndexStatus.Ready))
            .map(response, listOf(SearchBanner.Contacts), selectedFilter = null)
        return (mapped.body as SearchBody.Results).blocks.map { it.source to (it is SearchBlock.Banner) }
    }

    @Test
    fun `an answer that was asked for stands alone`() {
        assertEquals(listOf(SearchSource.Tools to false), sourcesFor("15 km to mi", hasTarget = true))
    }

    @Test
    fun `a text that may still become a name keeps the offer to search contacts`() {
        assertEquals(
            listOf(SearchSource.Tools to false, SearchSource.Contacts to true),
            sourcesFor("15 km", hasTarget = false),
        )
    }
}
