package dev.sebesta.dastlauncher.data.media

import android.app.PendingIntent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MediaCardBuilderTest {
    private val now = Instant.parse("2026-12-12T12:00:00Z")
    private val track = MediaTrackIdentity(mediaId = "1", title = "Title", artist = "Artist")
    private val transport = MediaTransportActions(supportsPlay = true, supportsPause = true)
    private val sessions = linkedMapOf<String, SessionState>()

    private fun session(
        packageName: String,
        state: MediaPlaybackState,
        title: String = "$packageName title",
        locallyHidden: Boolean = false,
        pausedAt: Instant? = null,
    ): SessionState =
        SessionState(
            key = packageName,
            controller = FakeSessionController(packageName),
            listOrder = sessions.size,
            profileKind = ProfileKind.Personal,
            playbackState = state,
            transportActions = transport,
            track = track,
            title = title,
            artist = "Artist",
            durationMs = 180_000,
            positionMs = 0,
            artwork = null,
            pausedAt = pausedAt,
            hiding = CardHiding(hidden = locallyHidden),
        ).also { sessions[packageName] = it }

    private fun builder() = MediaCardBuilder(
        sessionOf = sessions::get,
        snapshots = { sessions.values.map(SessionState::toSnapshot) },
        appLabelOf = { packageName -> "$packageName label" },
        clock = { now },
    )

    @Test
    fun `no qualifying session gives no card and no visible key`() {
        session("stopped.app", MediaPlaybackState.Stopped)
        val builder = builder()

        assertNull(builder.build(MediaProfileAvailability()))
        assertNull(builder.visibleKey)
    }

    @Test
    fun `a blank track title falls back to the app label`() {
        session("music.app", MediaPlaybackState.Playing, title = " ")

        assertEquals("music.app label", builder().build(MediaProfileAvailability())?.title)
    }

    @Test
    fun `a hidden session hands the card to the next qualifying session`() {
        session("hidden.app", MediaPlaybackState.Playing, locallyHidden = true)
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now)

        assertEquals("paused.app", builder().build(MediaProfileAvailability())?.packageName)
    }

    @Test
    fun `reset forgets the visible session`() {
        session("playing.app", MediaPlaybackState.Playing)
        val builder = builder()
        builder.build(MediaProfileAvailability())

        builder.reset()

        assertNull(builder.visibleKey)
    }

    private class FakeSessionController(
        override val packageName: String,
    ) : SessionController {
        override val key: String = packageName

        override fun playbackState(): PlaybackState? = null

        override fun metadata(): MediaMetadata? = null

        override fun transportControls(): SessionTransport =
            object : SessionTransport {
                override fun play() = Unit

                override fun pause() = Unit

                override fun skipToNext() = Unit

                override fun skipToPrevious() = Unit

                override fun stop() = Unit

                override fun seekTo(positionMs: Long) = Unit
            }

        override fun sessionActivity(): PendingIntent? = null

        override fun addCallback(callback: MediaController.Callback) = Unit

        override fun removeCallback(callback: MediaController.Callback) = Unit
    }
}
