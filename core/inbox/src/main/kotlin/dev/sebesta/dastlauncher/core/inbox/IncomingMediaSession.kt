package dev.sebesta.dastlauncher.core.inbox

/**
 * One media session the caller already read.
 * [listOrder] is the position in the system list; lower comes first when playback state ties.
 */
data class IncomingMediaSession(
    val id: String,
    val packageName: String,
    val profile: ProfileRef,
    val phase: PlaybackPhase,
    val listOrder: Int,
    val track: MediaTrack,
)
