package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Undo for the Shortcut sheet: removing a listed shortcut and restoring its snapshot returns the list
 * record, the favourite position, the folder membership and the custom label, not an append at the end.
 */
@RunWith(RobolectricTestRunner::class)
class ShortcutRestoreTest {
    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `restoring a removed listed shortcut returns it where it was`() = runStore {
        val alpha = app("Alpha")
        val pwa = shortcut("pwa")
        val omega = app("Omega")
        val folderId = checkNotNull(createFolder("Web", app("Browser")))

        assertTrue(addFavourite(alpha))
        assertTrue(addListedShortcutFavourite(pwa.key))
        assertTrue(addFavourite(omega))
        assertTrue(addFolderMember(folderId, pwa))
        assertTrue(rename(pwa, "Example"))
        val before = favourites.first()

        val snapshot = checkNotNull(snapshotShortcut(pwa.key))
        assertTrue(removeListedShortcut(pwa.key))
        assertEquals(emptyList<ShortcutKey>(), listedShortcuts.first())

        assertTrue(restoreShortcut(snapshot))
        assertEquals(listOf(pwa.key), listedShortcuts.first())
        assertEquals(before, favourites.first())
        assertEquals(
            listOf(FolderMember.App(app("Browser").key), FolderMember.Shortcut(pwa.key)),
            folders.first().single().members,
        )
        assertEquals(listOf("Example"), customLabels.first().map { it.label })

        // Undo tapped twice changes nothing the second time.
        assertTrue(restoreShortcut(snapshot))
        assertEquals(before, favourites.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `restoring recreates a folder the removal deleted`() = runStore {
        val pwa = shortcut("pwa")
        assertTrue(addFavourite(app("Alpha")))
        val folderId = checkNotNull(createFolder("Web", pwa))
        assertTrue(addListedShortcutFavourite(pwa.key))
        val before = favourites.first()

        val snapshot = checkNotNull(snapshotShortcut(pwa.key))
        assertTrue(removeListedShortcut(pwa.key))
        assertEquals(emptyList<Folder>(), folders.first())

        assertTrue(restoreShortcut(snapshot))
        assertEquals(before, favourites.first())
        assertEquals(folderId, folders.first().single().id)
        assertEquals("Web", folders.first().single().name)
        assertEquals(listOf(FolderMember.Shortcut(pwa.key)), folders.first().single().members)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `leaving favourites restores only the favourite position`() = runStore {
        val pwa = shortcut("pwa")
        assertTrue(addFavourite(app("Alpha")))
        assertTrue(addListedShortcutFavourite(pwa.key))
        assertTrue(addFavourite(app("Omega")))
        val before = favourites.first()

        val snapshot = checkNotNull(snapshotShortcut(pwa.key))
        assertTrue(removeFavourite(pwa))
        assertEquals(listOf(pwa.key), listedShortcuts.first())

        assertTrue(restoreShortcut(snapshot))
        assertEquals(before, favourites.first())
        assertEquals(listOf(pwa.key), listedShortcuts.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `an unstored shortcut has no snapshot`() = runStore {
        assertNull(snapshotShortcut(shortcut("absent").key))
        assertNull(snapshotShortcut(shortcut("secret", ProfileKind.Private).key))
    }
}

private const val TEST_TIMEOUT_MILLIS = 20_000L

private fun runStore(body: suspend LibraryStore.() -> Unit) = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder<LibraryDatabase>(context)
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()
    try {
        val store: LibraryStore = RoomLibraryStore(database, "dev.sebesta.dastlauncher")
        store.body()
    } finally {
        database.close()
    }
}

private fun app(activityClass: String) = LibraryTarget.App(
    AppKey(packageName = "dev.example", activityClass = activityClass, profile = ProfileKind.Personal),
)

private fun shortcut(shortcutId: String, profile: ProfileKind = ProfileKind.Personal) = LibraryTarget.Shortcut(
    ShortcutKey(packageName = "dev.example", shortcutId = shortcutId, profile = profile),
)
