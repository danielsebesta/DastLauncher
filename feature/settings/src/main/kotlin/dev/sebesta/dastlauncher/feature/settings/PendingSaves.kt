package dev.sebesta.dastlauncher.feature.settings

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class PendingSaves(private val scope: CoroutineScope, private val patience: Duration = 2.seconds) {
    private var running: List<Job> = emptyList()

    fun track(save: () -> Unit) {
        val before = jobs()
        save()
        running = running.filter { it.isActive } + (jobs() - before)
    }

    suspend fun await() {
        withTimeoutOrNull(patience) { running.joinAll() }
    }

    private fun jobs(): Set<Job> = scope.coroutineContext.job.children.toSet()
}
