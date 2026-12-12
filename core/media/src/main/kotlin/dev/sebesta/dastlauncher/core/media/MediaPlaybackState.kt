package dev.sebesta.dastlauncher.core.media

/** Mirrors `PlaybackState` values used for Home media card eligibility (spec 2.6). */
enum class MediaPlaybackState {
    None,
    Stopped,
    Paused,
    Playing,
    Buffering,
    Error,
}
