package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class LibraryPinFavouritesTest {
    private val personal = ShortcutKey("com.example.app", "shortcut-1", ProfileKind.Personal)
    private val work = ShortcutKey("com.example.app", "shortcut-1", ProfileKind.Work)

    private fun request(
        kind: PinRequestKind = PinRequestKind.Shortcut,
        profileKind: PinProfileKind = PinProfileKind.Personal,
        packageName: String = "com.example.app",
        itemId: String = "shortcut-1",
    ) = PinRequest(
        kind = kind,
        profileKind = profileKind,
        packageName = packageName,
        itemId = itemId,
        profileSerial = 0L,
        label = "",
        requestingAppLabel = "",
    )

    @Test
    fun `a favourite shortcut is already pinned`() = runTest {
        val store = FakeStore(favourites = listOf(FavouriteItem.Shortcut(personal)))

        assertTrue(LibraryPinFavourites(store).isPinned(request()))
    }

    @Test
    fun `a shortcut inside a folder is already pinned`() = runTest {
        val store = FakeStore(
            folders = listOf(Folder(1L, "Folder", listOf(FolderMember.Shortcut(personal)))),
        )

        assertTrue(LibraryPinFavourites(store).isPinned(request()))
    }

    @Test
    fun `a listed shortcut out of favourites is not pinned, so pinning restores it`() = runTest {
        val store = FakeStore(listed = listOf(personal))

        assertFalse(LibraryPinFavourites(store).isPinned(request()))
    }

    @Test
    fun `the same shortcut in another profile is a different pin`() = runTest {
        val store = FakeStore(favourites = listOf(FavouriteItem.Shortcut(work)))

        assertFalse(LibraryPinFavourites(store).isPinned(request()))
        assertTrue(
            LibraryPinFavourites(store).isPinned(request(profileKind = PinProfileKind.Work)),
        )
    }

    @Test
    fun `another shortcut or package is not this pin`() = runTest {
        val store = FakeStore(favourites = listOf(FavouriteItem.Shortcut(personal)))
        val favourites = LibraryPinFavourites(store)

        assertFalse(favourites.isPinned(request(itemId = "shortcut-2")))
        assertFalse(favourites.isPinned(request(packageName = "com.example.other")))
    }

    @Test
    fun `the app itself in favourites does not pin its shortcut`() = runTest {
        val store = FakeStore(
            favourites = listOf(
                FavouriteItem.App(AppKey("com.example.app", "com.example.app.Main", ProfileKind.Personal)),
            ),
            folders = listOf(
                Folder(
                    1L,
                    "Folder",
                    listOf(
                        FolderMember.App(
                            AppKey("com.example.app", "com.example.app.Main", ProfileKind.Personal),
                        ),
                    ),
                ),
            ),
        )

        assertFalse(LibraryPinFavourites(store).isPinned(request()))
    }

    @Test
    fun `a private space request is never pinned and never written`() = runTest {
        val store = FakeStore(
            favourites = listOf(
                FavouriteItem.Shortcut(ShortcutKey("com.example.app", "shortcut-1", ProfileKind.Private)),
            ),
        )
        val favourites = LibraryPinFavourites(store)
        val private = request(profileKind = PinProfileKind.Private)

        assertFalse(favourites.isPinned(private))
        assertFalse(favourites.add(private))
        assertTrue(store.listedWrites.isEmpty())
    }

    @Test
    fun `a widget request is never pinned and never written`() = runTest {
        val store = FakeStore(favourites = listOf(FavouriteItem.Shortcut(personal)))
        val favourites = LibraryPinFavourites(store)
        val widget = request(kind = PinRequestKind.AppWidget)

        assertFalse(favourites.isPinned(widget))
        assertFalse(favourites.add(widget))
        assertTrue(store.listedWrites.isEmpty())
    }

    @Test
    fun `adding a personal shortcut lists it and favourites it under its own key`() = runTest {
        val store = FakeStore()

        assertTrue(LibraryPinFavourites(store).add(request()))
        assertEquals(listOf(personal), store.listedWrites)
    }

    @Test
    fun `adding a work shortcut keeps the work profile on the key`() = runTest {
        val store = FakeStore()

        assertTrue(LibraryPinFavourites(store).add(request(profileKind = PinProfileKind.Work)))
        assertEquals(listOf(work), store.listedWrites)
    }

    @Test
    fun `a store refusal is reported, not hidden`() = runTest {
        val store = FakeStore(refuseWrites = true)

        assertFalse(LibraryPinFavourites(store).add(request()))
        assertEquals(listOf(personal), store.listedWrites)
    }

    private class FakeStore(
        favourites: List<FavouriteItem> = emptyList(),
        folders: List<Folder> = emptyList(),
        listed: List<ShortcutKey> = emptyList(),
        private val refuseWrites: Boolean = false,
    ) : LibraryStore {
        val listedWrites = mutableListOf<ShortcutKey>()

        override val favourites: Flow<List<FavouriteItem>> = flowOf(favourites)
        override val folders: Flow<List<Folder>> = flowOf(folders)
        override val customLabels: Flow<List<CustomLabel>> = flowOf(emptyList())
        override val hiddenApps: Flow<List<HiddenApp>> = flowOf(emptyList())
        override val popupContent: Flow<List<PopupContentOverride>> = flowOf(emptyList())
        override val listedShortcuts: Flow<List<ShortcutKey>> = flowOf(listed)

        override suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean {
            listedWrites += key
            return !refuseWrites
        }

        override suspend fun addFavourite(target: LibraryTarget): Boolean = false

        override suspend fun removeFavourite(target: LibraryTarget): Boolean = false

        override suspend fun removeListedShortcut(key: ShortcutKey): Boolean = false

        override suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean = false

        override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = null

        override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = false

        override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean = false

        override suspend fun createFolder(name: String, member: LibraryTarget): Long? = null

        override suspend fun renameFolder(folderId: Long, name: String): Boolean = false

        override suspend fun deleteFolder(folderId: Long): Boolean = false

        override suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean = false

        override suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean = false

        override suspend fun moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean = false

        override suspend fun rename(target: LibraryTarget, text: String): Boolean = false

        override suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean = false

        override suspend fun setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean = false

        override suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean = false

        override suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean = false

        override suspend fun restoreFolder(
            folderId: Long,
            name: String,
            members: List<LibraryTarget>,
            favouriteIndex: Int?,
        ): Boolean =
            false
    }
}
