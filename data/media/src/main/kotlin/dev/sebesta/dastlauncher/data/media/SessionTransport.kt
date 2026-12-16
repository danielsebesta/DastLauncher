package dev.sebesta.dastlauncher.data.media

/** The transport commands the card may send, behind an interface so playback can be tested with a fake. */
internal interface SessionTransport {
    fun play()

    fun pause()

    fun skipToNext()

    fun skipToPrevious()

    fun stop()

    fun seekTo(positionMs: Long)
}
