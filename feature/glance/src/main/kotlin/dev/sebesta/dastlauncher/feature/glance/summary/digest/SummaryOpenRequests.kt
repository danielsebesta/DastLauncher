package dev.sebesta.dastlauncher.feature.glance.summary.digest

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryOpenRequests @Inject constructor() {
    private val pending = MutableStateFlow(false)

    internal val requested: StateFlow<Boolean> = pending

    fun request() {
        pending.value = true
    }

    internal fun consume() {
        pending.value = false
    }
}
