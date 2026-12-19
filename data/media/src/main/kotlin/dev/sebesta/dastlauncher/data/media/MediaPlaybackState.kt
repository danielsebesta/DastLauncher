package dev.sebesta.dastlauncher.data.media

internal enum class MediaPlaybackState {
    None,
    Stopped,
    Paused,
    Playing,
    Buffering,
    Error,
}
