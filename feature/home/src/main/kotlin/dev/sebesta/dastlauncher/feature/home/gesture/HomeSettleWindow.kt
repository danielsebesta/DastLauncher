package dev.sebesta.dastlauncher.feature.home.gesture

class HomeSettleWindow(private val clock: () -> Long) {
    private var resetAtMs: Long? = null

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
