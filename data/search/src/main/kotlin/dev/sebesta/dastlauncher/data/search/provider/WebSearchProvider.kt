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

/**
 * One chip per enabled engine, in the user's order with the default first. Any non-empty text gets them. The engines
 * are read from the last emission, so the answer is ready in the frame of the keystroke (rule 69).
 *
 * A leading bang replaces that chip with one chip for the site the bang names. The user typed the bang, so this
 * still happens when the chosen engine is [WebEngine.None]. A bang with no query opens nothing.
 */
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
