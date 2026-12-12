package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController.Callback
import android.media.session.PlaybackState

/**
 * The slice of `MediaController` the repository reads, behind an interface so playback can be tested with a fake.
 * [key] must stay stable while the underlying session lives.
 */
internal interface SessionController {
    val packageName: String

    val key: String

    fun playbackState(): PlaybackState?

    fun metadata(): MediaMetadata?

    fun transportControls(): SessionTransport

    fun sessionActivity(): PendingIntent?

    fun addCallback(callback: Callback)

    fun removeCallback(callback: Callback)
}
