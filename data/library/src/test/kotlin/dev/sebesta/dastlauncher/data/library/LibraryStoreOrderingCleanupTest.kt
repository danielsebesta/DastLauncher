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

/**
 * Ordering and cleanup semantics around favourites and folders that
 * [LibraryStoreTest] does not pin. Only the long-standing [LibraryStore]
 * surface is used, so this file does not depend on the listed-shortcut
 * registry from PR #431.
 */
@RunWith(RobolectricTestRunner::class)
class LibraryStoreOrderingCleanupTest {
    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `removing an app favourite leaves its folder membership and label`() = runStore {
        val maps = app("Maps")
        val mail = app("Mail")
        val folderId = checkNotNull(createFolder("Daily", mail))
        assertTrue(addFolderMember(folderId, maps))
        assertTrue(addFavourite(maps))
        assertTrue(rename(maps, "Atlas"))

        assertTrue(removeFavourite(maps))

        assertEquals(listOf(FavouriteItem.Folder(folderId)), favourites.first())
        assertEquals(
            listOf(FolderMember.App(mail.key), FolderMember.App(maps.key)),
            folders.first().single().members,
        )
        assertEquals(listOf(CustomLabel(maps, "Atlas")), customLabels.first())
        assertFalse(removeFavourite(maps))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `removing a pinned shortcut favourite unpins it from folders and clears its label`() = runStore {
        val dial = shortcut("dial")
        val mail = app("Mail")
        val folderId = checkNotNull(createFolder("Daily", mail))
        assertTrue(addFolderMember(folderId, dial))
        assertTrue(addFavourite(dial))
        assertTrue(rename(dial, "Phone"))

        assertTrue(removeFavourite(dial))

        assertEquals(listOf(FavouriteItem.Folder(folderId)), favourites.first())
        assertEquals(listOf(FolderMember.App(mail.key)), folders.first().single().members)
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `unpinning a shortcut that empties its folder deletes the folder row`() = runStore {
        val dial = shortcut("dial")
        val mail = app("Mail")
        val folderId = checkNotNull(createFolder("Calls", dial))
        assertTrue(addFavourite(mail))
        assertTrue(addFavourite(dial))
        assertTrue(rename(dial, "Phone"))

        assertTrue(removeFavourite(dial))

        assertEquals(listOf(FavouriteItem.App(mail.key)), favourites.first())
        assertEquals(emptyList<Folder>(), folders.first())
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertFalse(deleteFolder(folderId))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `deleting a folder keeps a shortcut label while the shortcut stays pinned`() = runStore {
        val dial = shortcut("dial")
        val mail = app("Mail")
        val folderId = checkNotNull(createFolder("Daily", mail))
        assertTrue(addFolderMember(folderId, dial))
        assertTrue(addFavourite(dial))
        assertTrue(rename(dial, "Phone"))

        assertTrue(deleteFolder(folderId))

        assertEquals(listOf(FavouriteItem.Shortcut(dial.key)), favourites.first())
        assertEquals(listOf(CustomLabel(dial, "Phone")), customLabels.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `deleting a folder clears labels of shortcuts pinned only there`() = runStore {
        val dial = shortcut("dial")
        val folderId = checkNotNull(createFolder("Calls", dial))
        assertTrue(rename(dial, "Phone"))

        assertTrue(deleteFolder(folderId))

        assertEquals(emptyList<FavouriteItem>(), favourites.first())
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertFalse(rename(dial, "Phone"))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a member can sit in two folders and leaving one keeps the other`() = runStore {
        val maps = app("Maps")
        val first = checkNotNull(createFolder("One", maps))
        val second = checkNotNull(createFolder("Two", app("Mail")))
        assertTrue(addFolderMember(second, maps))
        assertTrue(addFolderMember(second, app("Notes")))

        assertTrue(removeFolderMember(first, maps))

        assertEquals(listOf(second), folders.first().map { it.id })
        assertEquals(
            listOf("Mail", "Maps", "Notes"),
            folders.first().single().members.map { (it as FolderMember.App).key.activityClass },
        )
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `favourite order compacts after removal and new favourites append`() = runStore {
        val alpha = app("Alpha")
        val beta = app("Beta")
        val gamma = app("Gamma")
        val delta = app("Delta")
        listOf(alpha, beta, gamma).forEach { assertTrue(addFavourite(it)) }

        assertTrue(removeFavourite(beta))
        assertTrue(addFavourite(delta))
        assertEquals(
            listOf(alpha, gamma, delta).map { FavouriteItem.App(it.key) },
            favourites.first(),
        )

        assertTrue(moveFavourite(FavouriteItem.App(delta.key), FavouriteItem.App(gamma.key)))
        assertTrue(moveFavourite(FavouriteItem.App(delta.key), FavouriteItem.App(delta.key)))
        assertFalse(moveFavourite(FavouriteItem.App(beta.key), FavouriteItem.App(alpha.key)))
        assertFalse(moveFavourite(FavouriteItem.App(alpha.key), FavouriteItem.App(beta.key)))
        assertEquals(
            listOf(alpha, delta, gamma).map { FavouriteItem.App(it.key) },
            favourites.first(),
        )
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `moving a folder among favourites moves it in the folder order too`() = runStore {
        val first = checkNotNull(createFolder("First", app("Alpha")))
        assertTrue(addFavourite(app("Beta")))
        val second = checkNotNull(createFolder("Second", app("Gamma")))
        assertEquals(listOf(first, second), folders.first().map { it.id })

        assertTrue(moveFavourite(FavouriteItem.Folder(second), FavouriteItem.Folder(first)))

        assertEquals(listOf(second, first), folders.first().map { it.id })
        assertEquals(FavouriteItem.Folder(second), favourites.first().first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `member order compacts after removal and new members append`() = runStore {
        val folderId = checkNotNull(createFolder("Trio", app("One")))
        assertTrue(addFolderMember(folderId, app("Two")))
        assertTrue(addFolderMember(folderId, app("Three")))

        assertTrue(removeFolderMember(folderId, app("Two")))
        assertTrue(addFolderMember(folderId, app("Four")))
        assertFalse(addFolderMember(folderId, app("Four")))

        assertEquals(
            listOf("One", "Three", "Four"),
            folders.first().single().members.map { (it as FolderMember.App).key.activityClass },
        )
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `folder writes refuse unknown folders overlong names and blank members`() = runStore {
        val maps = app("Maps")
        assertNull(createFolder("x".repeat(MAX_FOLDER_NAME_LENGTH + 1), maps))
        assertNull(createFolder("Daily", app("")))
        assertEquals(emptyList<FavouriteItem>(), favourites.first())

        val folderId = checkNotNull(createFolder("Daily", maps))
        assertFalse(renameFolder(folderId, "x".repeat(MAX_FOLDER_NAME_LENGTH + 1)))
        assertFalse(renameFolder(folderId + 100, "Other"))
        assertFalse(deleteFolder(folderId + 100))
        assertFalse(addFolderMember(folderId + 100, app("Mail")))
        assertFalse(removeFolderMember(folderId + 100, maps))
        assertEquals("Daily", folders.first().single().name)
        assertEquals(listOf(FolderMember.App(maps.key)), folders.first().single().members)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `an overlong rename is refused and keeps the previous label`() = runStore {
        val maps = app("Maps")
        assertTrue(rename(maps, "Atlas"))
        assertFalse(rename(maps, "x".repeat(MAX_CUSTOM_LABEL_LENGTH + 1)))
        assertEquals(listOf(CustomLabel(maps, "Atlas")), customLabels.first())

        val dial = shortcut("dial")
        val folderId = checkNotNull(createFolder("Calls", dial))
        // Pinned only through the folder: renaming is still allowed.
        assertTrue(rename(dial, "Phone"))
        assertEquals(
            setOf(CustomLabel(maps, "Atlas"), CustomLabel(dial, "Phone")),
            customLabels.first().toSet(),
        )
        assertTrue(deleteFolder(folderId))
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `hidden levels are independent per profile`() = runStore {
        val personal = app("Mail")
        val work = app("Mail", ProfileKind.Work)

        assertTrue(setHiddenLevel(personal.key, HiddenLevel.Never))
        assertEquals(listOf(HiddenApp(personal.key, HiddenLevel.Never)), hiddenApps.first())

        assertTrue(setHiddenLevel(work.key, HiddenLevel.SearchOnly))
        assertEquals(
            setOf(
                HiddenApp(personal.key, HiddenLevel.Never),
                HiddenApp(work.key, HiddenLevel.SearchOnly),
            ),
            hiddenApps.first().toSet(),
        )

        assertTrue(setHiddenLevel(personal.key, HiddenLevel.Shown))
        assertEquals(listOf(HiddenApp(work.key, HiddenLevel.SearchOnly)), hiddenApps.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `blank targets are never written anywhere`() = runStore {
        val blankApp = app("")
        val blankShortcut = shortcut(" ")
        val folderId = checkNotNull(createFolder("Daily", app("Mail")))

        assertFalse(addFavourite(blankApp))
        assertFalse(addFavourite(blankShortcut))
        assertFalse(addFolderMember(folderId, blankApp))
        assertFalse(rename(blankApp, "Alias"))
        assertFalse(setHiddenLevel(blankApp.key, HiddenLevel.Never))
        assertFalse(setPopupContent(blankApp.key, setOf(PopupContentBlock.Widget)))
        assertEquals(listOf(FavouriteItem.Folder(folderId)), favourites.first())
        assertEquals(emptyList<CustomLabel>(), customLabels.first())
        assertEquals(emptyList<HiddenApp>(), hiddenApps.first())
        assertEquals(emptyList<PopupContentOverride>(), popupContent.first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a stale popup row for the own entry is never exposed`() = runStoreWithDatabase { store, database ->
        val own = AppKey(OWN_PACKAGE, "Main", ProfileKind.Personal)
        val maps = app("Maps")
        val identity = checkNotNull(own.identity())
        database.customisationDao()
            .upsertPopupContent(own.toPopupContentEntity(identity, setOf(PopupContentBlock.Widget)))
        assertTrue(store.setPopupContent(maps.key, setOf(PopupContentBlock.Notifications)))

        assertEquals(
            listOf(PopupContentOverride(maps.key, setOf(PopupContentBlock.Notifications))),
            store.popupContent.first(),
        )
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
