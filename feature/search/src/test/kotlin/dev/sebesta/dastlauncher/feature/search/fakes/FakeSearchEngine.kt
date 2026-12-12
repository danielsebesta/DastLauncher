package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.data.search.SearchEngine
import dev.sebesta.dastlauncher.data.search.SearchResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

/**
 * An engine whose answers a test pushes by hand: [run] gives the flow of one text, and `emit` on it answers that run.
 * [started] and [cancelled] show which runs began and which ended without finishing.
 */
private const val BUFFER = 8

internal class FakeSearchEngine : SearchEngine {
    private val runs = mutableMapOf<String, MutableSharedFlow<SearchResponse>>()
    val started = mutableListOf<String>()
    val cancelled = mutableListOf<String>()

    fun run(text: String): MutableSharedFlow<SearchResponse> = runs.getOrPut(text) {
        MutableSharedFlow(extraBufferCapacity = BUFFER)
    }

    override fun search(text: String): Flow<SearchResponse> = run(text)
        .onStart { started += text }
        .onCompletion { cause -> if (cause != null) cancelled += text }
}
