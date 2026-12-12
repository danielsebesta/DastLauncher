package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LibraryStoreTest {
    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `favourites keep the order they are moved to`() = runStore {
        val alpha = app("Alpha")
        val beta = app("Beta", ProfileKind.Work)
        val pin = shortcut("pin")

        assertTrue(addFavourite(alpha))
        assertTrue(addFavourite(beta))
        assertTrue(addFavourite(pin))
        assertFalse(addFavourite(beta))
        assertEquals(listOf(alpha.asApp(), beta.asApp(), pin.asShortcut()), favourites.first())

        assertTrue(moveFavourite(fromIndex = 2, toIndex = 0))
        assertEquals(listOf(pin.asShortcut(), alpha.asApp(), beta.asApp()), favourites.first())
        assertFalse(moveFavourite(fromIndex = 3, toIndex = 0))
        assertEquals(listOf(pin.asShortcut(), alpha.asApp(), beta.asApp()), favourites.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `removing the last member deletes the folder`() = runStore {
        val trips = app("Trips")
        val notes = shortcut("notes")

        assertTrue(addFavourite(trips))
        val folderId = checkNotNull(createFolder("  Trips  ", notes))
        assertTrue(rename(notes, "Notes"))
        assertTrue(addFolderMember(folderId, trips))
        assertTrue(renameFolder(folderId, "  Days out  "))
        assertFalse(renameFolder(folderId, "   "))
        assertEquals(
            listOf(trips.asApp(), FavouriteItem.Folder(folderId)),
            favourites.first(),
        )
        assertEquals("Days out", folders.first().single().name)
        assertEquals(
            listOf(FolderMember.Shortcut(notes.key), FolderMember.App(trips.key)),
            folders.first().single().members,
        )

        assertTrue(removeFolderMember(folderId, trips))
        assertEquals(listOf(FolderMember.Shortcut(notes.key)), folders.first().single().members)
        assertEquals(listOf("Notes"), customLabels.first().map { it.label })

        assertTrue(removeFolderMember(folderId, notes))
        assertEquals(emptyList<Folder>(), folders.first())
        assertEquals(listOf(trips.asApp()), favourites.first())
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `private space entries are never written`() = runStore {
        val kept = app("Kept")
        val secret = app("Secret", ProfileKind.Private)
        val secretShortcut = shortcut("secret", ProfileKind.Private)

        assertTrue(addFavourite(kept))
        assertFalse(addFavourite(secret))
        assertFalse(addFavourite(secretShortcut))
        assertNull(createFolder("Hidden", secret))
        val folderId = checkNotNull(createFolder("Kept", kept))
        assertFalse(addFolderMember(folderId, secret))
        assertFalse(addFolderMember(folderId, secretShortcut))
        assertFalse(rename(secret, "Alias"))
        assertFalse(rename(secret, "   "))
        assertFalse(rename(secretShortcut, "Alias"))
        assertFalse(setHiddenLevel(secret.key, HiddenLevel.Never))
        assertFalse(setHiddenLevel(secret.key, HiddenLevel.Shown))

        assertEquals(listOf(kept.asApp(), FavouriteItem.Folder(folderId)), favourites.first())
        assertEquals(listOf(FolderMember.App(kept.key)), folders.first().single().members)
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertEquals(emptyList<HiddenApp>(), hiddenApps.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `blank rename clears the custom label`() = runStore {
        val calendar = app("Calendar")

        assertTrue(rename(calendar, "  Kalendář  "))
        assertEquals(listOf(CustomLabel(calendar, "Kalendář")), customLabels.first())
        assertTrue(rename(calendar, "   "))
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertTrue(rename(calendar, ""))
        assertEquals(emptyList<CustomLabel>(), customLabels.first())

        val dial = shortcut("dial")
        assertFalse(rename(dial, "Phone"))
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertTrue(addFavourite(dial))
        assertTrue(rename(dial, "\n Phone \n"))
        assertEquals(listOf(CustomLabel(dial, "Phone")), customLabels.first())
        assertTrue(rename(dial, ""))
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `hidden level keeps the favourite`() = runStore {
        val maps = app("Maps")

        assertTrue(addFavourite(maps))
        assertTrue(setHiddenLevel(maps.key, HiddenLevel.SearchOnly))
        assertEquals(listOf(HiddenApp(maps.key, HiddenLevel.SearchOnly)), hiddenApps.first())
        assertEquals(listOf(maps.asApp()), favourites.first())

        assertTrue(setHiddenLevel(maps.key, HiddenLevel.Never))
        assertEquals(listOf(HiddenApp(maps.key, HiddenLevel.Never)), hiddenApps.first())
        assertEquals(listOf(maps.asApp()), favourites.first())

        assertTrue(setHiddenLevel(maps.key, HiddenLevel.Shown))
        assertEquals(emptyList<HiddenApp>(), hiddenApps.first())
        assertEquals(listOf(maps.asApp()), favourites.first())
    }
}

private const val TEST_TIMEOUT_MILLIS = 20_000L

private fun runStore(body: suspend LibraryStore.() -> Unit) = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder<LibraryDatabase>(context)
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()
    try {
        val store: LibraryStore = RoomLibraryStore(database)
        store.body()
    } finally {
        database.close()
    }
}

private fun app(activityClass: String, profile: ProfileKind = ProfileKind.Personal) = LibraryTarget.App(
    AppKey(packageName = "dev.example", activityClass = activityClass, profile = profile),
)

private fun shortcut(shortcutId: String, profile: ProfileKind = ProfileKind.Personal) = LibraryTarget.Shortcut(
    ShortcutKey(packageName = "dev.example", shortcutId = shortcutId, profile = profile),
)

private fun LibraryTarget.App.asApp() = FavouriteItem.App(key)

private fun LibraryTarget.Shortcut.asShortcut() = FavouriteItem.Shortcut(key)
