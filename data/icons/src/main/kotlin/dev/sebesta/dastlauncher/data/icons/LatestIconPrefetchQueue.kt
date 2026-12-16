package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/** Keeps only the newest visibility window and cancels work for a scroll position that is already stale. */
internal class LatestIconPrefetchQueue(
    scope: CoroutineScope,
    prefetch: suspend (List<AppEntryId>, Int) -> Unit,
) {
    private val requests = Channel<Pair<List<AppEntryId>, Int>>(Channel.CONFLATED)

    init {
        scope.launch {
            var active: Job? = null
            for ((ids, sizePx) in requests) {
                active?.cancel()
                active = launch { prefetch(ids, sizePx) }
            }
        }
    }

    fun submit(ids: List<AppEntryId>, sizePx: Int) {
        if (ids.isNotEmpty()) requests.trySend(ids to sizePx)
    }
}
