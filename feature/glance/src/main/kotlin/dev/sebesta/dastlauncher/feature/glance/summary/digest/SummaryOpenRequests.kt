package dev.sebesta.dastlauncher.feature.glance.summary.digest

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryOpenRequests @Inject constructor() {
    internal enum class Target { Scheduled, Quiet }

    private val pending = MutableStateFlow<Target?>(null)

    internal val requested: StateFlow<Target?> = pending

    fun request(quiet: Boolean = false) {
        pending.value = if (quiet) Target.Quiet else Target.Scheduled
    }

    internal fun consume() {
        pending.value = null
    }
}
