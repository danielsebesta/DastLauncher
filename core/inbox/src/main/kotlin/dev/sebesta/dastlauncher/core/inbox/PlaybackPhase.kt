package dev.sebesta.dastlauncher.core.inbox

/** Playback phase the caller copied from the session. Ended phases clear the card. */
enum class PlaybackPhase {
    PLAYING,
    BUFFERING,
    PAUSED,
    STOPPED,
    NONE,
    ERROR,
}

internal fun PlaybackPhase.hasEnded(): Boolean = when (this) {
    PlaybackPhase.STOPPED, PlaybackPhase.NONE, PlaybackPhase.ERROR -> true
    PlaybackPhase.PLAYING, PlaybackPhase.BUFFERING, PlaybackPhase.PAUSED -> false
}
