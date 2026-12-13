package dev.sebesta.dastlauncher.data.notifications.inbox
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaStoreTest {
    @Test
    fun appearShowsThePlayingSession() {
        val store = MediaStore()
        store.appear(sampleSession(track = MediaTrack(title = "Song", artist = "Band")))

        val card = store.snapshot().card
        assertEquals("Song", card?.title)
        assertEquals("Band", card?.artist)
        assertEquals(PlaybackPhase.PLAYING, card?.phase)
        assertEquals(listOf("session"), store.snapshot().activeSessionIds)
    }

    @Test
    fun updateChangesTheTrack() {
        val store = MediaStore()
        store.appear(sampleSession(track = MediaTrack(title = "Old", artist = "Band")))
        store.update(sampleSession(track = MediaTrack(title = "New", artist = "Band", trackKey = "new")))

        assertEquals("New", store.snapshot().card?.title)
        assertEquals(listOf("session"), store.snapshot().activeSessionIds)
    }

    @Test
    fun clearDropsTheSession() {
        val store = MediaStore()
        store.appear(sampleSession())

        store.clear("session")

        assertNull(store.snapshot().card)
        assertTrue(store.snapshot().activeSessionIds.isEmpty())
    }

    @Test
    fun revokeAccessDropsEverySession() {
        val store = MediaStore()
        store.appear(sampleSession(id = "a"))
        store.appear(sampleSession(id = "b", listOrder = 1, packageName = "dev.example.radio"))

        store.revokeAccess()

        assertNull(store.snapshot().card)
        assertTrue(store.snapshot().activeSessionIds.isEmpty())
    }

    @Test
    fun endedPlaybackClearsTheCard() {
        val store = MediaStore()
        store.appear(sampleSession(phase = PlaybackPhase.STOPPED))
        assertNull(store.snapshot().card)

        store.appear(sampleSession(phase = PlaybackPhase.PLAYING))
        store.update(sampleSession(phase = PlaybackPhase.ERROR))
        assertNull(store.snapshot().card)

        store.appear(sampleSession(phase = PlaybackPhase.PLAYING))
        store.update(sampleSession(phase = PlaybackPhase.NONE))
        assertNull(store.snapshot().card)
        assertTrue(store.snapshot().activeSessionIds.isEmpty())
    }

    @Test
    fun unavailableProfileClearsOnlyThatProfile() {
        val store = MediaStore()
        val work = sampleProfile(id = "work", kind = ProfileKind.WORK)
        val privateProfile = sampleProfile(id = "private", kind = ProfileKind.PRIVATE)
        store.appear(sampleSession(id = "work", profile = work, packageName = "dev.example.work"))
        store.appear(sampleSession(id = "personal", listOrder = 1))
        store.appear(
            sampleSession(
                id = "private",
                listOrder = 2,
                profile = privateProfile,
                packageName = "dev.example.vault",
            ),
        )

        assertEquals(setOf("work", "personal", "private"), store.snapshot().activeSessionIds.toSet())

        store.setProfileAvailable("work", available = false)
        store.appear(sampleSession(id = "work-late", profile = work, packageName = "dev.example.work"))
        assertEquals(setOf("personal", "private"), store.snapshot().activeSessionIds.toSet())

        store.setProfileAvailable("private", available = false)
        assertEquals(listOf("personal"), store.snapshot().activeSessionIds)
    }
}
