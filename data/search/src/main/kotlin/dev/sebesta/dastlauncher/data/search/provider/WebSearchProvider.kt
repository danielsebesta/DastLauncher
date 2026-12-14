package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf

/**
 * One chip per enabled engine, in the user's order with the default first. Any non-empty text gets them. The engines
 * are read from the last emission, so the answer is ready in the frame of the keystroke (rule 69).
 */
internal class WebSearchProvider(private val engines: StateFlow<List<WebEngine>>) : SearchProvider {
    override val source = SearchSource.Web

    override fun search(query: SearchQuery): Flow<List<SearchResult>> {
        val text = query.text.trim()
        if (text.isEmpty()) return flowOf(emptyList())
        return flowOf(engines.value.filterNot { it == WebEngine.None }.map { WebResult(it, it.urlFor(text)) })
    }
}
