package dev.sebesta.dastlauncher.feature.home.gesture

/**
 * The 1500 ms idle rule of the gestures spec rule 13 (decision D3): home is settled only when none of the events
 * that unsettle it happened in the last 1500 ms — coming to the front; an overlay closing or the column returning
 * to its start; a touch on home ending; or an earlier Home press, whatever it did.
 *
 * Memory only, as the spec section 7 asks. [clock] is a monotonic millisecond clock in the app and a manually
 * advanced fake in tests, so the window is tested in virtual time.
 */
class HomeSettleWindow(private val clock: () -> Long) {
    private var resetAtMs: Long? = null

    /** Restarts the window. Until it has been restarted once, home is not settled. */
    fun reset() {
        resetAtMs = clock()
    }

    fun isSettled(): Boolean {
        val resetAt = resetAtMs ?: return false
        return clock() - resetAt >= IDLE_MS
    }

    companion object {
        const val IDLE_MS = 1500L
    }
}
