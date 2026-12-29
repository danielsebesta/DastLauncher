package dev.sebesta.dastlauncher.data.media

internal interface SessionTransport {
    fun play()

    fun pause()

    fun skipToNext()

    fun skipToPrevious()

    fun stop()

    fun seekTo(positionMs: Long)
}
