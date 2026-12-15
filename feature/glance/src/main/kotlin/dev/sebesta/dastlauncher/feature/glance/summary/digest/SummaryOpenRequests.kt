package dev.sebesta.dastlauncher.feature.glance.summary.digest

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The summary notification's tap, carried from the home activity to the summary sheet. A request made before the
 * sheet's view model exists is kept until it takes it, so a tap that starts home cold still opens the summary.
 */
@Singleton
class SummaryOpenRequests @Inject constructor() {
    private val pending = MutableStateFlow(false)

    internal val requested: StateFlow<Boolean> = pending

    /** Asks the summary sheet to open once home shows it. */
    fun request() {
        pending.value = true
    }

    internal fun consume() {
        pending.value = false
    }
}
