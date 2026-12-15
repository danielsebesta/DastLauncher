package dev.sebesta.dastlauncher.data.notifications

/**
 * Coalesces rebuild requests so a burst of listener callbacks costs one pass plus at most one more: callbacks that
 * arrive while a pass is queued or running fold into [again] instead of queueing their own read of the system's
 * active set.
 */
internal class RebuildCoalescer {
    private val lock = Any()
    private var queued = false
    private var again = false

    /** Registers a request; returns true when the caller must start a drain. */
    fun offer(): Boolean = synchronized(lock) {
        if (queued) {
            again = true
            false
        } else {
            queued = true
            true
        }
    }

    /** Marks one pass done; returns true while another pass is owed. */
    fun passDone(): Boolean = synchronized(lock) {
        if (again) {
            again = false
            true
        } else {
            queued = false
            false
        }
    }

    /** Drops every pending request, for when the queued pass can no longer run. */
    fun reset() = synchronized(lock) {
        queued = false
        again = false
    }
}
