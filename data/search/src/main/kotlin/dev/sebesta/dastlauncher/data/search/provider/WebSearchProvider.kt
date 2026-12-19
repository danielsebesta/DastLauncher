package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

internal class WebSearchProvider(private val engines: StateFlow<List<WebEngine>>) : SearchProvider {
    override val source = SearchSource.Web

    override fun search(query: SearchQuery): Flow<List<SearchResult>> = flowOf(results(query.text.trim()))

    private fun results(text: String): List<SearchResult> {
        if (text.isEmpty()) return emptyList()
        val bang = BangParser.parse(text)
        if (bang != null) return listOfNotNull(bang.url?.let { WebResult(WebEngine(bang.id, bang.site, null), it) })
        return engines.value.filterNot { it == WebEngine.None }.map { WebResult(it, it.urlFor(text)) }
    }
}
