package dev.sebesta.dastlauncher.benchmark

import android.graphics.Bitmap
import android.graphics.Color
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import androidx.test.platform.app.InstrumentationRegistry

internal class TestPlayer : AutoCloseable {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val covers = listOf(Color.RED, Color.BLUE, Color.GREEN).map(::cover)
    private var track = 0
    private val session: MediaSession

    init {
        instrumentation.uiAutomation
            .executeShellCommand("cmd notification allow_listener ${TargetApp.NOTIFICATION_LISTENER}")
            .close()
        session = MediaSession(instrumentation.context, "benchmark")
        session.setCallback(
            object : MediaSession.Callback() {
                override fun onSkipToNext() {
                    track++
                    show()
                }
            },
            Handler(Looper.getMainLooper()),
        )
        show()
        session.isActive = true
    }

    override fun close() = session.release()

    private fun show() {
        session.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "Track $track")
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "Benchmark")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, TRACK_MILLIS)
                .putBitmap(MediaMetadata.METADATA_KEY_ART, covers[track % covers.size])
                .build(),
        )
        session.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY or PlaybackState.ACTION_SKIP_TO_NEXT,
                )
                .setState(PlaybackState.STATE_PLAYING, 0L, 1f)
                .build(),
        )
    }

    private fun cover(color: Int): Bitmap =
        Bitmap.createBitmap(COVER_SIZE, COVER_SIZE, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }

    private companion object {
        const val COVER_SIZE = 600
        const val TRACK_MILLIS = 200_000L
    }
}
