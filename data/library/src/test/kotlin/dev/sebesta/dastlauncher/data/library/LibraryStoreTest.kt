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

        assertTrue(moveFavourite(pin.asShortcut(), alpha.asApp()))
        assertEquals(listOf(pin.asShortcut(), alpha.asApp(), beta.asApp()), favourites.first())
        assertFalse(moveFavourite(app("Absent").asApp(), alpha.asApp()))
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
    fun `a member moves within its folder`() = runStore {
        val one = app("One")
        val two = app("Two")
        val three = app("Three")

        val folderId = checkNotNull(createFolder("Trio", one))
        assertTrue(addFolderMember(folderId, two))
        assertTrue(addFolderMember(folderId, three))

        assertTrue(moveFolderMember(folderId, three, toIndex = 0))
        assertEquals(
            listOf(FolderMember.App(three.key), FolderMember.App(one.key), FolderMember.App(two.key)),
            folders.first().single().members,
        )
        assertFalse(moveFolderMember(folderId, one, toIndex = 3))
        assertFalse(moveFolderMember(folderId, app("Absent"), toIndex = 0))
        assertFalse(moveFolderMember(folderId + 1, one, toIndex = 0))
        assertEquals(
            listOf(FolderMember.App(three.key), FolderMember.App(one.key), FolderMember.App(two.key)),
            folders.first().single().members,
        )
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
        assertFalse(setPopupContent(secret.key, setOf(PopupContentBlock.Shortcuts)))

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
    fun `the own entry can never be hidden or renamed`() = runStore {
        val own = app("DastLauncher", packageName = OWN_PACKAGE)

        assertFalse(setHiddenLevel(own.key, HiddenLevel.SearchOnly))
        assertFalse(setHiddenLevel(own.key, HiddenLevel.Never))
        assertFalse(setHiddenLevel(own.key, HiddenLevel.Shown))
        assertFalse(rename(own, "Settings"))
        assertFalse(rename(own, ""))

        assertEquals(emptyList<HiddenApp>(), hiddenApps.first())
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a stale hidden row for the own entry is never exposed`() = runStoreWithDatabase { store, database ->
        val own = app("DastLauncher", packageName = OWN_PACKAGE)
        val maps = app("Maps")
        val identity = checkNotNull(own.key.identity())
        database.customisationDao().upsertHidden(own.key.toHiddenEntity(identity, HIDDEN_NEVER))
        assertTrue(store.setHiddenLevel(maps.key, HiddenLevel.Never))

        assertEquals(listOf(HiddenApp(maps.key, HiddenLevel.Never)), store.hiddenApps.first())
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

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `popup content overrides persist and an empty set restores the default`() = runStore {
        val maps = app("Maps")
        val work = app("Mail", ProfileKind.Work)

        assertTrue(setPopupContent(maps.key, setOf(PopupContentBlock.Notifications)))
        assertTrue(setPopupContent(work.key, setOf(PopupContentBlock.Widget, PopupContentBlock.Shortcuts)))
        assertEquals(
            setOf(
                PopupContentOverride(maps.key, setOf(PopupContentBlock.Notifications)),
                PopupContentOverride(work.key, setOf(PopupContentBlock.Widget, PopupContentBlock.Shortcuts)),
            ),
            popupContent.first().toSet(),
        )

        assertTrue(setPopupContent(maps.key, setOf(PopupContentBlock.Notifications, PopupContentBlock.Widget)))
        assertEquals(
            PopupContentOverride(maps.key, setOf(PopupContentBlock.Notifications, PopupContentBlock.Widget)),
            popupContent.first().single { it.key == maps.key },
        )

        assertTrue(setPopupContent(maps.key, emptySet()))
        assertEquals(
            setOf(PopupContentOverride(work.key, setOf(PopupContentBlock.Widget, PopupContentBlock.Shortcuts))),
            popupContent.first().toSet(),
        )
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a listed shortcut survives leaving favourites`() = runStore {
        val pwa = shortcut("pwa")
        val folderId = checkNotNull(createFolder("Web", app("Browser")))

        assertTrue(addListedShortcutFavourite(pwa.key))
        assertEquals(listOf(pwa.key), listedShortcuts.first())
        assertTrue(addFolderMember(folderId, pwa))
        assertTrue(rename(pwa, "Example"))

        assertTrue(removeFavourite(pwa))
        assertEquals(listOf(pwa.key), listedShortcuts.first())
        assertEquals(
            listOf(FolderMember.Shortcut(pwa.key)),
            folders.first().single().members.filterIsInstance<FolderMember.Shortcut>(),
        )
        assertEquals(listOf("Example"), customLabels.first().map { it.label })

        // Pinning it again restores only the favourite row; the listed record is not duplicated.
        assertTrue(addListedShortcutFavourite(pwa.key))
        assertEquals(listOf(pwa.key), listedShortcuts.first())
        assertTrue(favourites.first().contains(pwa.asShortcut()))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `removing a listed shortcut removes it everywhere`() = runStore {
        val pwa = shortcut("pwa")
        val folderId = checkNotNull(createFolder("Web", app("Browser")))
        assertTrue(addListedShortcutFavourite(pwa.key))
        assertTrue(addFolderMember(folderId, pwa))
        assertTrue(rename(pwa, "Example"))

        assertTrue(removeListedShortcut(pwa.key))
        assertEquals(emptyList<ShortcutKey>(), listedShortcuts.first())
        assertFalse(favourites.first().contains(pwa.asShortcut()))
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertFalse(removeListedShortcut(pwa.key))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `private listed shortcuts are never written`() = runStore {
        val secret = shortcut("secret", ProfileKind.Private)
        assertFalse(addListedShortcutFavourite(secret.key))
        assertEquals(emptyList<ShortcutKey>(), listedShortcuts.first())
        assertEquals(emptyList<FavouriteItem>(), favourites.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `replacing the listed registry touches nothing else and refuses private keys whole`() = runStore {
        val pwa = shortcut("pwa")
        val other = shortcut("other")
        val secret = shortcut("secret", ProfileKind.Private)
        assertTrue(addListedShortcutFavourite(pwa.key))
        assertTrue(rename(pwa, "Example"))

        assertTrue(replaceListedShortcuts(listOf(other.key, other.key)))
        assertEquals(listOf(other.key), listedShortcuts.first())
        // The favourite row and label stay for the caller to reconcile; only the registry changed.
        assertTrue(favourites.first().contains(pwa.asShortcut()))
        assertEquals(listOf("Example"), customLabels.first().map { it.label })

        assertFalse(replaceListedShortcuts(listOf(pwa.key, secret.key)))
        assertEquals(listOf(other.key), listedShortcuts.first())

        assertTrue(replaceListedShortcuts(emptyList()))
        assertEquals(emptyList<ShortcutKey>(), listedShortcuts.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the own entry can never get a popup content override`() = runStore {
        val own = app("DastLauncher", packageName = OWN_PACKAGE)

        assertFalse(setPopupContent(own.key, setOf(PopupContentBlock.Shortcuts)))
        assertEquals(emptyList<PopupContentOverride>(), popupContent.first())
    }
}

private const val TEST_TIMEOUT_MILLIS = 20_000L

private const val OWN_PACKAGE = "dev.sebesta.dastlauncher"

private fun runStore(body: suspend LibraryStore.() -> Unit) = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder<LibraryDatabase>(context)
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()
    try {
        val store: LibraryStore = RoomLibraryStore(database, OWN_PACKAGE)
        store.body()
    } finally {
        database.close()
    }
}

private fun runStoreWithDatabase(body: suspend (LibraryStore, LibraryDatabase) -> Unit) = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder<LibraryDatabase>(context)
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()
    try {
        val store: LibraryStore = RoomLibraryStore(database, OWN_PACKAGE)
        body(store, database)
    } finally {
        database.close()
    }
}

private fun app(
    activityClass: String,
    profile: ProfileKind = ProfileKind.Personal,
    packageName: String = "dev.example",
) = LibraryTarget.App(
    AppKey(packageName = packageName, activityClass = activityClass, profile = profile),
)

private fun shortcut(shortcutId: String, profile: ProfileKind = ProfileKind.Personal) = LibraryTarget.Shortcut(
    ShortcutKey(packageName = "dev.example", shortcutId = shortcutId, profile = profile),
)

private fun LibraryTarget.App.asApp() = FavouriteItem.App(key)

private fun LibraryTarget.Shortcut.asShortcut() = FavouriteItem.Shortcut(key)
