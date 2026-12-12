package dev.sebesta.dastlauncher.core.media

/**
 * Stable identity for the current track on a session. The data layer updates this when metadata changes so hide/unhide
 * rules can detect a new track.
 */
data class MediaTrackIdentity(
    val mediaId: String?,
    val title: String?,
    val artist: String?,
)
