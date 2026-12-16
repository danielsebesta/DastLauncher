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

/**
 * The player switcher's pin, which [MediaCardSelector] does not own: [MediaCardBuilder.step] moves the card to the
 * next qualifying session, the automatic choice retakes the card once the stepped-to session stops qualifying or is
 * hidden, and [MediaCardBuilder.reset] forgets the pin. Notifications and media spec 2.6: two or more active sessions
 * put a switcher chip on the card so the user can step through the active players.
 */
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
        hiddenTrack: MediaTrackIdentity? = null,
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
            seekable = true,
            artwork = null,
            pausedAt = pausedAt,
            locallyHidden = locallyHidden,
            hiddenTrack = hiddenTrack,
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
    fun `the switcher counts and indexes the qualifying sessions only`() {
        session("a.app", MediaPlaybackState.Playing)
        session("b.app", MediaPlaybackState.Paused, pausedAt = now)
        session("c.app", MediaPlaybackState.Stopped)

        val content = builder().build(MediaProfileAvailability())

        assertEquals("a.app", content?.packageName)
        assertEquals(0, content?.switcherIndex)
        assertEquals(2, content?.switcherCount)
    }

    @Test
    fun `stepping cycles through every qualifying session and wraps`() {
        listOf("a.app", "b.app", "c.app").forEach { session(it, MediaPlaybackState.Playing) }
        val builder = builder()
        builder.build(MediaProfileAvailability())

        val shown = mutableListOf(builder.visibleKey)
        repeat(3) {
            builder.step()
            builder.build(MediaProfileAvailability())
            shown += builder.visibleKey
        }

        assertEquals(listOf("a.app", "b.app", "c.app", "a.app"), shown)
    }

    @Test
    fun `stepping does nothing with a single qualifying session`() {
        session("only.app", MediaPlaybackState.Playing)
        val builder = builder()
        builder.build(MediaProfileAvailability())

        builder.step()
        val content = builder.build(MediaProfileAvailability())

        assertEquals("only.app", content?.packageName)
        assertEquals(1, content?.switcherCount)
        assertNull(content?.switcherIndex)
    }

    @Test
    fun `a stepped to session keeps the card over the playing session it passed`() {
        session("playing.app", MediaPlaybackState.Playing)
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now)
        val builder = builder()
        assertEquals("playing.app", builder.build(MediaProfileAvailability())?.packageName)

        builder.step()
        val stepped = builder.build(MediaProfileAvailability())

        assertEquals("paused.app", stepped?.packageName)
        assertFalse(stepped!!.transport.isPlaying)
        assertTrue(stepped.transport.playPauseEnabled)
        assertEquals(1, stepped.switcherIndex)
    }

    @Test
    fun `the automatic choice retakes the card when the stepped to session stops qualifying`() {
        session("playing.app", MediaPlaybackState.Playing)
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now)
        val builder = builder()
        builder.build(MediaProfileAvailability())
        builder.step()
        assertEquals("paused.app", builder.build(MediaProfileAvailability())?.packageName)

        // The paused player left the keep window.
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now.minus(MediaCardSelector.pausedVisibleDuration))

        assertEquals("playing.app", builder.build(MediaProfileAvailability())?.packageName)
    }

    @Test
    fun `the automatic choice retakes the card when the stepped to session is hidden`() {
        session("playing.app", MediaPlaybackState.Playing)
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now)
        val builder = builder()
        builder.build(MediaProfileAvailability())
        builder.step()
        assertEquals("paused.app", builder.build(MediaProfileAvailability())?.packageName)

        session("paused.app", MediaPlaybackState.Paused, pausedAt = now, locallyHidden = true, hiddenTrack = track)

        assertEquals("playing.app", builder.build(MediaProfileAvailability())?.packageName)
    }

    @Test
    fun `reset forgets the pin`() {
        session("playing.app", MediaPlaybackState.Playing)
        session("paused.app", MediaPlaybackState.Paused, pausedAt = now)
        val builder = builder()
        builder.build(MediaProfileAvailability())
        builder.step()
        assertEquals("paused.app", builder.build(MediaProfileAvailability())?.packageName)

        builder.reset()

        assertNull(builder.visibleKey)
        assertEquals("playing.app", builder.build(MediaProfileAvailability())?.packageName)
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
