package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.data.search.SearchEngine
import dev.sebesta.dastlauncher.data.search.SearchResponse
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

private const val BUFFER = 8

internal class FakeSearchEngine : SearchEngine {
    private val runs = mutableMapOf<String, MutableSharedFlow<SearchResponse>>()
    val started = mutableListOf<String>()
    val cancelled = mutableListOf<String>()

    fun run(text: String): MutableSharedFlow<SearchResponse> = runs.getOrPut(text) {
        MutableSharedFlow(extraBufferCapacity = BUFFER)
    }

    var isWarm = false
        private set

    override suspend fun warmUp() {
        isWarm = true
        try {
            awaitCancellation()
        } finally {
            isWarm = false
        }
    }

    override fun search(text: String): Flow<SearchResponse> = run(text)
        .onStart { started += text }
        .onCompletion { cause -> if (cause != null) cancelled += text }
}
