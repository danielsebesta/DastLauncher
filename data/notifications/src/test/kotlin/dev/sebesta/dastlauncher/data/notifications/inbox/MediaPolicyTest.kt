package dev.sebesta.dastlauncher.data.notifications.inbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPolicyTest {
    @Test
    fun remoteArtworkIsDiscarded() {
        val store = MediaStore()
        store.appear(
            sampleSession(
                track = MediaTrack(
                    title = "Song",
                    artwork = ArtworkOffer(uri = "HTTPS://cdn.example/art.jpg"),
                ),
            ),
        )

        val remoteOnly = store.snapshot()
        assertEquals(MediaArtwork(), remoteOnly.card?.artwork)
        assertFalse(remoteOnly.toString().contains("https://"))
        assertFalse(remoteOnly.toString().contains("HTTPS://"))

        store.update(
            sampleSession(
                track = MediaTrack(
                    title = "Song",
                    artwork = ArtworkOffer(uri = "https://cdn.example/art.jpg", inlineBitmap = true),
                ),
            ),
        )
        val inlineKept = store.snapshot()
        assertNull(inlineKept.card?.artwork?.contentUri)
        assertEquals(true, inlineKept.card?.artwork?.inline)
        assertFalse(inlineKept.toString().contains("https://"))

        store.update(
            sampleSession(
                track = MediaTrack(
                    title = "Song",
                    artwork = ArtworkOffer(uri = "content://media/external/images/1"),
                ),
            ),
        )
        assertEquals("content://media/external/images/1", store.snapshot().card?.artwork?.contentUri)

        store.updateSettings(MediaSettings(showAlbumArtwork = false))
        assertEquals(MediaArtwork(), store.snapshot().card?.artwork)
        store.updateSettings(MediaSettings(showAlbumArtwork = true))
        assertEquals("content://media/external/images/1", store.snapshot().card?.artwork?.contentUri)
    }

    @Test
    fun pausedSessionCollapsesWhenTheWindowEnds() {
        var now = 0L
        val store = MediaStore(nowMillis = { now })
        store.appear(sampleSession(phase = PlaybackPhase.PAUSED, track = MediaTrack(title = "Paused")))
        assertEquals("Paused", store.snapshot().card?.title)

        store.updateSettings(MediaSettings(keepPausedPlayerBriefly = false))
        assertNull(store.snapshot().card)

        store.updateSettings(MediaSettings(keepPausedPlayerBriefly = true))
        assertEquals("Paused", store.snapshot().card?.title)

        now = PAUSED_PLAYER_WINDOW_MILLIS - 1
        assertEquals("Paused", store.snapshot().card?.title)
        now = PAUSED_PLAYER_WINDOW_MILLIS
        assertNull(store.snapshot().card)

        store.update(sampleSession(phase = PlaybackPhase.PLAYING, track = MediaTrack(title = "Paused")))
        assertEquals(PlaybackPhase.PLAYING, store.snapshot().card?.phase)
    }

    @Test
    fun playingSessionBeatsAPausedOne() {
        val store = MediaStore()
        store.appear(
            sampleSession(
                id = "paused",
                phase = PlaybackPhase.PAUSED,
                listOrder = 0,
                track = MediaTrack(title = "Paused"),
            ),
        )
        store.appear(
            sampleSession(
                id = "playing",
                phase = PlaybackPhase.PLAYING,
                listOrder = 1,
                track = MediaTrack(title = "Playing"),
            ),
        )

        assertEquals("playing", store.snapshot().card?.sessionId)
        assertEquals(listOf("paused", "playing"), store.snapshot().activeSessionIds)

        store.clear("playing")
        store.appear(sampleSession(id = "first", listOrder = 0, track = MediaTrack(title = "First")))
        store.appear(sampleSession(id = "second", listOrder = 1, track = MediaTrack(title = "Second")))
        assertEquals("first", store.snapshot().card?.sessionId)
    }

    @Test
    fun hiddenSessionReturnsWhenTheTrackChanges() {
        val store = MediaStore(nowMillis = { 0L })
        store.appear(sampleSession(id = "a", listOrder = 0, track = MediaTrack(title = "Old")))
        store.hide("a")

        val hidden = store.snapshot()
        assertNull(hidden.card)
        assertEquals(listOf("a"), hidden.activeSessionIds)

        store.appear(sampleSession(id = "b", listOrder = 1, track = MediaTrack(title = "Other")))
        assertEquals("b", store.snapshot().card?.sessionId)

        store.update(sampleSession(id = "a", listOrder = 0, track = MediaTrack(title = "New", trackKey = "new")))
        assertEquals("a", store.snapshot().card?.sessionId)
        assertEquals("New", store.snapshot().card?.title)
    }
}
