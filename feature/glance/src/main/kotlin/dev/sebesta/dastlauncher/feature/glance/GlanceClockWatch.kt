package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

internal class GlanceClockWatch(
    private val scope: CoroutineScope,
    private val changes: Flow<Unit>,
    private val onChange: () -> Unit,
) {
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch { changes.collect { onChange() } }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
