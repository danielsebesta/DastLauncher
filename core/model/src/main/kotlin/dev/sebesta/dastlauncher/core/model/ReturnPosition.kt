package dev.sebesta.dastlauncher.core.model

/**
 * Where a launch happened, so returning to the launcher can restore exactly that place (queue item 17).
 * Each surface keeps its own remembered position for the last app launched from it; favourites, the
 * alphabetical list, folders and search never overwrite each other.
 */
enum class LaunchSurface {
    Favourites,
    List,
    Folder,
    Search,
}

/**
 * The row and scroll position to restore after [appKey] was launched from [surface]. [launchedAtElapsedMs]
 * is a monotonic clock reading (`SystemClock.elapsedRealtime`), never wall time, so clock changes cannot
 * extend or shorten the window. [section] is the list section the row sat in, when the surface has sections.
 */
data class ReturnPosition(
    val appKey: String,
    val surface: LaunchSurface,
    val section: String?,
    val itemIndex: Int,
    val scrollOffsetPx: Int,
    val launchedAtElapsedMs: Long,
)

/**
 * Remembers the last launch per surface and hands it back only inside the window (30 seconds by default,
 * Daniel's choice): returning quickly restores the exact row, returning later forgets it and the launcher
 * starts at favourites as usual. Pure logic with the clock passed in; expiry is evaluated on return, so
 * nothing polls or wakes the device. A new launch replaces the remembered one for its surface, and
 * [invalidate] forgets everything when the user does something else first (search, mode or profile change,
 * launcher restart — a fresh tracker starts empty).
 */
class ReturnPositionTracker(
    private val windowMs: Long = DEFAULT_WINDOW_MS,
) {
    private val remembered = mutableMapOf<LaunchSurface, ReturnPosition>()

    /** Records a launch, replacing any earlier one from the same surface. A non-positive window records nothing. */
    fun onLaunch(position: ReturnPosition) {
        if (windowMs <= 0) return
        remembered[position.surface] = position
    }

    /**
     * The position to restore on return to [surface] at monotonic time [nowElapsedMs], or null when there is
     * none or the window has passed. Either way the remembered launch is consumed: a second return without a
     * new launch restores nothing.
     */
    fun onReturn(
        surface: LaunchSurface,
        nowElapsedMs: Long,
    ): ReturnPosition? {
        val position = remembered.remove(surface) ?: return null
        val ageMs = nowElapsedMs - position.launchedAtElapsedMs
        return position.takeIf { ageMs in 0..windowMs }
    }

    /** Forgets every remembered launch, e.g. after searching or switching mode or profile. */
    fun invalidate() {
        remembered.clear()
    }

    companion object {
        const val DEFAULT_WINDOW_MS: Long = 30_000
    }
}
