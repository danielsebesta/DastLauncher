package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState

/** Delegates to one `MediaController`. The key is identity-based: it is stable while we keep this wrapper. */
internal class AndroidSessionController(
    private val controller: MediaController,
) : SessionController {
    override val packageName: String = controller.packageName
    override val key: String = "$packageName#${controller.hashCode().toString(16)}"

    override fun playbackState(): PlaybackState? = controller.playbackState

    override fun metadata(): MediaMetadata? = controller.metadata

    override fun transportControls(): SessionTransport = AndroidSessionTransport(controller.transportControls)

    override fun sessionActivity(): PendingIntent? = controller.sessionActivity

    override fun addCallback(callback: MediaController.Callback) {
        controller.registerCallback(callback)
    }

    override fun removeCallback(callback: MediaController.Callback) {
        controller.unregisterCallback(callback)
    }
}

private class AndroidSessionTransport(
    private val controls: MediaController.TransportControls,
) : SessionTransport {
    override fun play() = controls.play()

    override fun pause() = controls.pause()

    override fun skipToNext() = controls.skipToNext()

    override fun skipToPrevious() = controls.skipToPrevious()

    override fun stop() = controls.stop()

    override fun seekTo(positionMs: Long) = controls.seekTo(positionMs)
}
