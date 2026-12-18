package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class MediaCardSelectorTest {
    private val now = Instant.parse("2026-12-12T12:00:00Z")
    private val track = MediaTrackIdentity(mediaId = "1", title = "Title", artist = "Artist")
    private val fullTransport =
        MediaTransportActions(
            supportsSkipToPrevious = true,
            supportsSkipToNext = true,
            supportsPause = true,
            supportsPlay = true,
            supportsStop = true,
        )

    private fun session(
        packageName: String,
        listOrder: Int,
        state: MediaPlaybackState,
        profileKind: ProfileKind = ProfileKind.Personal,
        locallyHidden: Boolean = false,
        hiddenTrack: MediaTrackIdentity? = null,
        pausedAt: Instant? = null,
        transport: MediaTransportActions = fullTransport,
    ) = MediaSessionSnapshot(
        packageName = packageName,
        key = "$packageName#$listOrder",
        profileKind = profileKind,
        listOrder = listOrder,
        playbackState = state,
        transportActions = transport,
        track = track,
        durationMs = 180_000,
        locallyHidden = locallyHidden,
        hiddenTrack = hiddenTrack,
        pausedAt = pausedAt,
    )

    private fun select(
        vararg sessions: MediaSessionSnapshot,
        keepPaused: Boolean = true,
        availability: MediaProfileAvailability = MediaProfileAvailability(),
        pausedDuration: Duration? = MediaCardSelector.pausedVisibleDuration,
    ): MediaCardSelection =
        MediaCardSelector.select(
            sessions = sessions.toList(),
            now = now,
            keepPausedPlayerBriefly = keepPaused,
            profileAvailability = availability,
            pausedDuration = pausedDuration,
        )

    @Test
    fun `prefers playing or buffering over paused`() {
        val paused = session("paused.app", listOrder = 0, state = MediaPlaybackState.Paused, pausedAt = now)
        val playing = session("playing.app", listOrder = 1, state = MediaPlaybackState.Playing)
        val buffering = session("buffer.app", listOrder = 2, state = MediaPlaybackState.Buffering)

        assertEquals("playing.app", select(paused, playing).visibleSession?.packageName)
        assertEquals("buffer.app", select(paused, buffering).visibleSession?.packageName)
    }

    @Test
    fun `equal state keeps media session manager list order`() {
        val first = session("first.app", listOrder = 0, state = MediaPlaybackState.Playing)
        val second = session("second.app", listOrder = 1, state = MediaPlaybackState.Playing)
        assertEquals("first.app", select(second, first).visibleSession?.packageName)
    }

    @Test
    fun `locally hidden active session shows no card`() {
        val hidden =
            session(
                "hidden.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                locallyHidden = true,
            )
        val result = select(hidden)
        assertNull(result.visibleSession)
        assertNull(result.transport)
    }

    @Test
    fun `a hidden session gives the card to the next qualifying session`() {
        val hidden =
            session(
                "hidden.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                locallyHidden = true,
                hiddenTrack = track,
            )
        val other =
            session(
                "other.app",
                listOrder = 1,
                state = MediaPlaybackState.Paused,
                pausedAt = now,
            )
        val result = select(hidden, other)
        assertEquals("other.app", result.visibleSession?.packageName)
        assertEquals(1, result.switcherIndex)
    }

    @Test
    fun `a hidden session returns when playback continues on a new track`() {
        val hidden =
            session(
                "hidden.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                locallyHidden = true,
                hiddenTrack = MediaTrackIdentity(mediaId = "old", title = "Old", artist = "Artist"),
            )
        assertEquals("hidden.app", select(hidden).visibleSession?.packageName)
    }

    @Test
    fun `paused session stays visible for fifteen minutes when keep setting is on`() {
        val paused =
            session(
                "paused.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now.minus(MediaCardSelector.pausedVisibleDuration).plusSeconds(1),
            )
        assertEquals("paused.app", select(paused, keepPaused = true).visibleSession?.packageName)
    }

    @Test
    fun `paused session collapses after fifteen minutes`() {
        val paused =
            session(
                "paused.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now.minus(MediaCardSelector.pausedVisibleDuration),
            )
        assertNull(select(paused, keepPaused = true).visibleSession)
    }

    @Test
    fun `paused session collapses immediately when keep setting is off`() {
        val paused =
            session(
                "paused.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now,
            )
        assertNull(select(paused, keepPaused = false).visibleSession)
    }

    @Test
    fun `configured pause linger replaces the fifteen minute default`() {
        val paused =
            session(
                "paused.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now.minus(Duration.ofMinutes(2)),
            )
        assertNull(select(paused, pausedDuration = Duration.ofMinutes(1)).visibleSession)
        assertEquals(
            "paused.app",
            select(paused, pausedDuration = Duration.ofMinutes(5)).visibleSession?.packageName,
        )
    }

    @Test
    fun `zero pause linger collapses at once and no expiry keeps the card`() {
        val paused =
            session(
                "paused.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now.minus(Duration.ofDays(1)),
            )
        assertNull(select(paused, pausedDuration = Duration.ZERO).visibleSession)
        assertEquals("paused.app", select(paused, pausedDuration = null).visibleSession?.packageName)
    }

    @Test
    fun `stopped none and error collapse immediately`() {
        val states =
            listOf(
                MediaPlaybackState.Stopped,
                MediaPlaybackState.None,
                MediaPlaybackState.Error,
            )
        states.forEach { state ->
            assertNull(select(session("end.app", listOrder = 0, state = state)).visibleSession)
        }
        assertNull(select().visibleSession)
    }

    @Test
    fun `stop is included only when neither skip action is supported`() {
        val withSkips =
            session(
                "skips.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                transport =
                MediaTransportActions(
                    supportsSkipToPrevious = true,
                    supportsSkipToNext = true,
                    supportsPause = true,
                ),
            )
        val withoutSkips =
            session(
                "radio.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                transport =
                MediaTransportActions(
                    supportsPause = true,
                    supportsStop = true,
                ),
            )
        assertFalse(select(withSkips).transport!!.stopIncluded)
        assertTrue(select(withoutSkips).transport!!.stopIncluded)
        assertTrue(select(withoutSkips).transport!!.stopEnabled)
    }

    @Test
    fun `private session is ignored when private space is locked`() {
        val personal = session("personal.app", listOrder = 1, state = MediaPlaybackState.Paused, pausedAt = now)
        val privateSession =
            session(
                "private.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                profileKind = ProfileKind.Private,
            )
        val availability = MediaProfileAvailability(privateSpaceAvailable = false)
        val result = select(privateSession, personal, availability = availability)
        assertEquals("personal.app", result.visibleSession?.packageName)
    }

    @Test
    fun `work session is ignored when work profile is paused`() {
        val personal = session("personal.app", listOrder = 1, state = MediaPlaybackState.Playing)
        val work =
            session(
                "work.app",
                listOrder = 0,
                state = MediaPlaybackState.Playing,
                profileKind = ProfileKind.Work,
            )
        val availability = MediaProfileAvailability(workProfileAvailable = false)
        assertEquals("personal.app", select(work, personal, availability = availability).visibleSession?.packageName)
    }

    @Test
    fun `switcher index is set when two or more sessions qualify`() {
        val first = session("first.app", listOrder = 0, state = MediaPlaybackState.Playing)
        val second =
            session(
                "second.app",
                listOrder = 1,
                state = MediaPlaybackState.Paused,
                pausedAt = now,
            )
        val result = select(first, second)
        assertEquals(0, result.switcherIndex)
        assertEquals("first.app", result.visibleSession?.packageName)
    }

    @Test
    fun `switcher index is null with a single qualifying session`() {
        val only = session("only.app", listOrder = 0, state = MediaPlaybackState.Playing)
        assertNull(select(only).switcherIndex)
    }

    @Test
    fun `play pause enablement follows playback state`() {
        val playing = session("play.app", listOrder = 0, state = MediaPlaybackState.Playing)
        val paused =
            session(
                "pause.app",
                listOrder = 0,
                state = MediaPlaybackState.Paused,
                pausedAt = now,
                transport = MediaTransportActions(supportsPlay = true),
            )
        assertTrue(select(playing).transport!!.isPlaying)
        assertTrue(select(playing).transport!!.playPauseEnabled)
        assertFalse(select(paused).transport!!.isPlaying)
        assertTrue(select(paused, keepPaused = true).transport!!.playPauseEnabled)
    }
}
