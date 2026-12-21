package dev.sebesta.dastlauncher.feature.mediacard

internal enum class TrackChangeDirection(val travelSign: Float) {
    Next(travelSign = 1f),
    Previous(travelSign = -1f),
}

internal fun trackEnterOffsetFraction(direction: TrackChangeDirection): Float =
    -direction.travelSign * TRACK_SHIFT_FRACTION

internal fun trackExitOffsetFraction(direction: TrackChangeDirection): Float =
    direction.travelSign * TRACK_SHIFT_FRACTION

internal fun trackOffsetFraction(direction: TrackChangeDirection, entered: Float, left: Float): Float =
    trackEnterOffsetFraction(direction) * (1f - entered) + trackExitOffsetFraction(direction) * left

internal fun textScale(entered: Float, left: Float): Float =
    1f + (TEXT_ENTER_SCALE - 1f) * (1f - entered) + (TEXT_EXIT_SCALE - 1f) * left

internal fun coverScale(entered: Float, left: Float): Float =
    1f + (COVER_ENTER_SCALE - 1f) * (1f - entered) + (COVER_EXIT_SCALE - 1f) * left

private const val COVER_ENTER_SCALE = 1.14f
private const val COVER_EXIT_SCALE = 1.06f
private const val TEXT_ENTER_SCALE = 0.97f
private const val TEXT_EXIT_SCALE = 0.99f

private const val TRACK_SHIFT_FRACTION = 0.18f

internal fun trackIdentityKey(sessionAppLabel: String, title: String, artist: String): String =
    listOf(sessionAppLabel, title, artist).joinToString(separator = "\u0000")

internal fun trackAnnouncementLabel(title: String, artist: String, sessionAppLabel: String): String =
    listOf(title, artist).filter { it.isNotBlank() }.joinToString(separator = ", ")
        .ifBlank { sessionAppLabel }

internal class TrackDirectionTracker(initialTrackKey: String) {
    private var lastTrackKey: String = initialTrackKey
    private var current: TrackChangeDirection = TrackChangeDirection.Next
    private var pending: TrackChangeDirection? = null
    private var pendingAtMs: Long = 0L

    fun noteSkip(direction: TrackChangeDirection, nowMs: Long) {
        pending = direction
        pendingAtMs = nowMs
    }

    fun directionFor(trackKey: String, nowMs: Long): TrackChangeDirection {
        if (trackKey == lastTrackKey) return current
        lastTrackKey = trackKey
        val noted = pending?.takeIf { nowMs - pendingAtMs <= PENDING_DIRECTION_TTL_MS }
        pending = null
        current = noted ?: TrackChangeDirection.Next
        return current
    }
}

private const val PENDING_DIRECTION_TTL_MS = 4_000L

internal const val TRACK_ANNOUNCE_SETTLE_MS = 700L
