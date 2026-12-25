package dev.sebesta.dastlauncher.data.search

import kotlinx.coroutines.flow.Flow

interface SearchProvider {
    val source: SearchSource

    fun search(query: SearchQuery): Flow<List<SearchResult>>

    suspend fun warmUp() = Unit
}
