package dev.sebesta.dastlauncher.data.notifications.inbox

/**
 * Visible card plus the active sessions in system-list order.
 * [card] is null when playback has ended, the pause window has elapsed, or the session is hidden.
 */
internal data class MediaSnapshot(
    val card: MediaCard?,
    val activeSessionIds: List<String>,
)
