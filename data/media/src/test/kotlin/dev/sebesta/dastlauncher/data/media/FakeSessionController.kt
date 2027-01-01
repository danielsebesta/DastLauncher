package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState

internal class FakeSessionController(
    override val packageName: String,
    override val key: String = packageName,
) : SessionController {
    var playback: PlaybackState? = null
    var media: MediaMetadata? = null
    val transport = FakeTransport()
    val callbacks = mutableListOf<MediaController.Callback>()

    fun emitPlayback(state: PlaybackState) {
        playback = state
        callbacks.forEach { it.onPlaybackStateChanged(state) }
    }

    fun emitMetadata(value: MediaMetadata) {
        media = value
        callbacks.forEach { it.onMetadataChanged(value) }
    }

    override fun playbackState(): PlaybackState? = playback

    var metadataReads = 0

    override fun metadata(): MediaMetadata? {
        metadataReads++
        return media
    }

    override fun transportControls(): SessionTransport = transport

    var playerScreen: PendingIntent? = null

    override fun sessionActivity() = playerScreen

    override fun addCallback(callback: MediaController.Callback) {
        callbacks += callback
    }

    override fun removeCallback(callback: MediaController.Callback) {
        callbacks -= callback
    }
}

internal class FakeTransport : SessionTransport {
    val calls = mutableListOf<String>()

    override fun play() {
        calls += "play"
    }

    override fun pause() {
        calls += "pause"
    }

    override fun skipToNext() {
        calls += "next"
    }

    override fun skipToPrevious() {
        calls += "previous"
    }

    override fun stop() {
        calls += "stop"
    }

    override fun seekTo(positionMs: Long) {
        calls += "seek $positionMs"
    }
}
