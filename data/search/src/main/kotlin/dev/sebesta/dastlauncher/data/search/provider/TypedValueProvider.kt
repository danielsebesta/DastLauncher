package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.search.SearchProvider
import dev.sebesta.dastlauncher.data.search.SearchQuery
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.typed.TypedValueDetector
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal class TypedValueProvider : SearchProvider {
    override val source = SearchSource.TypedValues

    override fun search(query: SearchQuery): Flow<List<SearchResult>> =
        flowOf(listOfNotNull(TypedValueDetector.detect(query.text)?.let(::TypedValueResult)))
}
