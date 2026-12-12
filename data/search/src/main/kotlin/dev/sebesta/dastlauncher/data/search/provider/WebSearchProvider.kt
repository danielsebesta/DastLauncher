package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** One chip per enabled engine, in the user's order with the default first. Any non-empty text gets them. */
internal class WebSearchProvider(private val engines: Flow<List<WebEngine>>) : SearchProvider {
    override val source = SearchSource.Web

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val text = query.text.trim()
        if (text.isEmpty()) return flowOf(emptyList())
        return engines.map { list -> list.map { WebResult(it, it.urlFor(text)) } }
    }
}
