package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController.Callback
import android.media.session.PlaybackState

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
