package dev.sebesta.dastlauncher.core.inbox

/** The media card Home may show. Remote artwork URLs are never present. */
data class MediaCard(
    val sessionId: String,
    val packageName: String,
    val profile: ProfileRef,
    val phase: PlaybackPhase,
    val title: String,
    val artist: String,
    val artwork: MediaArtwork,
)
