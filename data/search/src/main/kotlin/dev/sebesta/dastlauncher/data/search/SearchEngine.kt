package dev.sebesta.dastlauncher.data.search

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

/** Runs all providers for a text and combines their answers. */
interface SearchEngine {
    /**
     * One run for [text]. The flow emits a response each time a source answers and stays open to follow sources
     * that change; collect it until a new text arrives. A source that fails or is slow never breaks the run.
     */
    fun search(text: String): Flow<SearchResponse>

    /** Every new text cancels the previous run, so a cancelled run never shows results (rule 33). */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun search(texts: Flow<String>): Flow<SearchResponse> = texts.flatMapLatest { search(it) }
}
