package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class IconPrefetchQueue(
    scope: CoroutineScope,
    private val prefetch: suspend (List<AppEntryId>, Int) -> Unit,
    private val batchSize: Int = DEFAULT_BATCH_SIZE,
) {
    private class Pending(val ids: List<AppEntryId>, val sizePx: Int)

    private val visible = AtomicReference<Pending?>(null)
    private val warmup = AtomicReference<Pending?>(null)
    private val warmupReleased = AtomicBoolean(false)
    private val wake = Channel<Unit>(Channel.CONFLATED)

    init {
        scope.launch {
            for (signal in wake) drain()
        }
    }

    fun submitVisible(ids: List<AppEntryId>, sizePx: Int) {
        if (ids.isEmpty()) return
        visible.set(Pending(ids.distinct(), sizePx))
        wake.trySend(Unit)
    }

    fun submitWarmup(ids: List<AppEntryId>, sizePx: Int) {
        if (ids.isEmpty()) return
        warmup.set(Pending(ids.distinct(), sizePx))
        wake.trySend(Unit)
    }

    fun releaseWarmup() {
        if (warmupReleased.compareAndSet(false, true)) wake.trySend(Unit)
    }

    private suspend fun drain() {
        var lane = nextLane()
        while (lane != null) {
            takeBatch(lane)?.let { batch -> prefetch(batch.ids, batch.sizePx) }
            lane = nextLane()
        }
    }

    private fun takeBatch(lane: AtomicReference<Pending?>): Pending? {
        val pending = lane.get() ?: return null
        val rest = pending.ids.drop(batchSize).takeIf { it.isNotEmpty() }?.let { Pending(it, pending.sizePx) }
        return if (lane.compareAndSet(pending, rest)) Pending(pending.ids.take(batchSize), pending.sizePx) else null
    }

    private fun nextLane(): AtomicReference<Pending?>? = when {
        visible.get() != null -> visible
        warmupReleased.get() && warmup.get() != null -> warmup
        else -> null
    }

    private companion object {
        const val DEFAULT_BATCH_SIZE = 6
    }
}
