package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.ProducerScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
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
    // Providers are called and collected here, off the caller's thread: the calculator, the
    // converter and the usage snapshot must not run on the main thread per keystroke.
    private val dispatcher: CoroutineDispatcher? = null,
) : SearchEngine {
    override fun search(text: String): Flow<SearchResponse> = channelFlow {
        val query = SearchQuery(text, normalizer)
        val active = if (text.isBlank()) emptyList() else providers.filter { query.isLongEnoughFor(it.source) }
        val run = Run(text, active, this)
        if (active.isEmpty()) {
            run.publishFirst()
            return@channelFlow
        }
        val context = dispatcher ?: currentCoroutineContext()
        for (provider in active) launch(context) { run.collect(provider, query) }
        launch(context) {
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
        private val sendMutex = Mutex()
        private var sequence = 0L
        private var lastSent = 0L
        private val rows = HashMap<SearchProvider, List<SearchResult>>()
        private val settled = HashSet<SearchProvider>()
        private var deadlinePassed = false
        private var decided = false
        private var bestMatch: SearchResult? = null

        suspend fun publishFirst() = publish { true }

        suspend fun onDeadline() = publish {
            deadlinePassed = true
            true
        }

        /** Rule 35: a provider that throws, or has no answer in time, contributes nothing and breaks nothing. */
        suspend fun collect(provider: SearchProvider, query: SearchQuery) = coroutineScope {
            val collector = launch {
                flow { emitAll(provider.search(query)) }
                    .catch { if (it !is Exception) throw it }
                    .collect { answer ->
                        publish {
                            rows[provider] = answer
                            settled += provider
                            true
                        }
                    }
            }
            val watchdog = launch {
                delay(config.providerTimeoutMillis)
                mutex.withLock { if (provider !in settled) collector.cancel(CancellationException("Timed out")) }
            }
            collector.join()
            watchdog.cancel()
            publish { settled.add(provider) }
        }

        /**
         * Applies [update] and publishes the resulting response. The send happens outside the state
         * mutex, so a slow collector cannot block the other providers or the timeout watchdog; a
         * sequence number keeps a delayed send from overwriting a newer response.
         */
        private suspend fun publish(update: () -> Boolean) {
            val (number, next) = mutex.withLock {
                if (!update()) return
                decideBestMatch()
                ++sequence to response()
            }
            sendMutex.withLock {
                if (number > lastSent) {
                    lastSent = number
                    out.send(next)
                }
            }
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
