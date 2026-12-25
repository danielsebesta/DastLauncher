package dev.sebesta.dastlauncher.data.search

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

interface SearchEngine {
    fun search(text: String): Flow<SearchResponse>

    suspend fun warmUp() = Unit

    @OptIn(ExperimentalCoroutinesApi::class)
    fun search(texts: Flow<String>): Flow<SearchResponse> = texts.flatMapLatest { search(it) }
}
