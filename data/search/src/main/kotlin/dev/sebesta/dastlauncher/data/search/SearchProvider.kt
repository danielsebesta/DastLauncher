package dev.sebesta.dastlauncher.data.search

import kotlinx.coroutines.flow.Flow

/**
 * One source of results. Each provider runs on its own: a provider that throws, or does not answer within the
 * engine's timeout, contributes nothing to that run and never affects the others.
 *
 * The flow is cancellable. Every emission replaces the provider's previous rows, so a streaming provider can answer
 * early and again later. It may stay open to follow changes, such as a profile locking while search is open.
 */
interface SearchProvider {
    val source: SearchSource

    fun search(query: SearchQuery): Flow<List<SearchResult>>
}
