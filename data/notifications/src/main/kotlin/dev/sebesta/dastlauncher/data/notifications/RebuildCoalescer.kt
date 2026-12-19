package dev.sebesta.dastlauncher.data.notifications

internal class RebuildCoalescer {
    private val lock = Any()
    private var queued = false
    private var again = false

    fun offer(): Boolean = synchronized(lock) {
        if (queued) {
            again = true
            false
        } else {
            queued = true
            true
        }
    }

    fun passDone(): Boolean = synchronized(lock) {
        if (again) {
            again = false
            true
        } else {
            queued = false
            false
        }
    }

    fun reset() = synchronized(lock) {
        queued = false
        again = false
    }
}
