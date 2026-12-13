package dev.sebesta.dastlauncher.data.media

/** Mirrors `PlaybackState` values used for Home media card eligibility (spec 2.6). */
internal enum class MediaPlaybackState {
    None,
    Stopped,
    Paused,
    Playing,
    Buffering,
    Error,
}
