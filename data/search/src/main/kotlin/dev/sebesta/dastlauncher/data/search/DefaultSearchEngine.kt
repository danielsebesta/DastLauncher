package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class DefaultSearchEngine(
    private val providers: Collection<SearchProvider>,
    private val normalizer: TextNormalizer,
    private val config: SearchConfig = SearchConfig(),
) : SearchEngine {
    override fun search(text: String): Flow<SearchResponse> = channelFlow {
        val query = SearchQuery(text, normalizer)
        val active = if (text.isBlank()) emptyList() else providers.filter { query.isLongEnoughFor(it.source) }
        val run = Run(text, active, this)
        if (active.isEmpty()) {
            run.publishFirst()
            return@channelFlow
        }
        for (provider in active) launch { run.collect(provider, query) }
        launch {
            delay(config.bestMatchDeadlineMillis)
            run.onDeadline()
        }
    }

    /** The state of one run, guarded by a mutex because providers answer from their own coroutines. */
    private inner class Run(
        private val text: String,
        private val active: List<SearchProvider>,
        private val out: ProducerScope<SearchResponse>,
    ) {
        private val mutex = Mutex()
        private val rows = HashMap<SearchProvider, List<SearchResult>>()
        private val settled = HashSet<SearchProvider>()
        private var deadlinePassed = false
        private var decided = false
        private var bestMatch: SearchResult? = null

        suspend fun publishFirst() = mutex.withLock { publish() }

        suspend fun onDeadline() = mutex.withLock {
            deadlinePassed = true
            publish()
        }

        /** Rule 35: a provider that throws, or has no answer in time, contributes nothing and breaks nothing. */
        suspend fun collect(provider: SearchProvider, query: SearchQuery) = coroutineScope {
            val collector = launch {
                flow { emitAll(provider.search(query)) }
                    .catch { if (it !is Exception) throw it }
                    .collect { answer ->
                        mutex.withLock {
                            rows[provider] = answer
                            settled += provider
                            publish()
                        }
                    }
            }
            val watchdog = launch {
                delay(config.providerTimeoutMillis)
                mutex.withLock { if (provider !in settled) collector.cancel(CancellationException("Timed out")) }
            }
            collector.join()
            watchdog.cancel()
            mutex.withLock { if (settled.add(provider)) publish() }
        }

        private suspend fun publish() {
            decideBestMatch()
            out.send(response())
        }

        private fun decideBestMatch() {
            // A result that has disappeared, such as a Private Space app whose space locked, is decided again.
            val current = bestMatch
            if (decided && current != null && rows.values.none { current in it }) decided = false
            if (decided) return
            val instantSettled = active.filter { !it.source.isStreaming }.all { it in settled }
            if (instantSettled) {
                bestMatch = BestMatchSelector.select(bySource(), instantOnly = true)
                decided = bestMatch != null
            }
            if (!decided && (deadlinePassed || active.all { it in settled })) {
                bestMatch = BestMatchSelector.select(bySource(), instantOnly = false)
                decided = true
            }
        }

        private fun bySource(): Map<SearchSource, List<SearchResult>> =
            rows.entries.groupBy({ it.key.source }, { it.value }).mapValues { (_, lists) -> lists.flatten() }

        private fun response(): SearchResponse {
            val grouped = bySource()
            val blocks = SearchSource.entries.filter { it.isBlock }.mapNotNull { source ->
                grouped[source]?.takeIf { it.isNotEmpty() }?.let { ResultBlock(source, it) }
            }
            val chips = grouped[SearchSource.TypedValues].orEmpty() + grouped[SearchSource.Web].orEmpty()
            val complete = active.all { it in settled }
            return SearchResponse(text, blocks, chips, bestMatch, decided || active.isEmpty(), complete)
        }
    }
}
