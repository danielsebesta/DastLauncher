package dev.sebesta.dastlauncher.data.notifications.inbox

/** Playback phase the caller copied from the session. Ended phases clear the card. */
internal enum class PlaybackPhase {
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
