package dev.sebesta.dastlauncher.core.model

enum class LaunchSurface {
    Favourites,
    List,
    Folder,
    Search,
}

data class ReturnPosition(
    val appKey: String,
    val surface: LaunchSurface,
    val section: String?,
    val itemIndex: Int,
    val scrollOffsetPx: Int,
    val launchedAtElapsedMs: Long,
)

class ReturnPositionTracker(
    private val windowMs: Long = DEFAULT_WINDOW_MS,
) {
    private val remembered = mutableMapOf<LaunchSurface, ReturnPosition>()

    fun onLaunch(position: ReturnPosition) {
        if (windowMs <= 0) return
        remembered[position.surface] = position
    }

    fun onReturn(
        surface: LaunchSurface,
        nowElapsedMs: Long,
    ): ReturnPosition? {
        val position = remembered.remove(surface) ?: return null
        val ageMs = nowElapsedMs - position.launchedAtElapsedMs
        return position.takeIf { ageMs in 0..windowMs }
    }

    fun invalidate() {
        remembered.clear()
    }

    companion object {
        const val DEFAULT_WINDOW_MS: Long = 30_000
    }
}
