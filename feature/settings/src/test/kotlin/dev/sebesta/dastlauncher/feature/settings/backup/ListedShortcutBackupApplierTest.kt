package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ListedShortcutFolder
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.settings.backup.fakes.InMemoryBackupLibraryStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

/**
 * The listed section as a replacement: registry, favourite row, folder membership and label land
 * where the file says, a shortcut the file no longer lists is removed from the list, and the
 * platform is told the complete pinned set afterwards.
 */
class ListedShortcutBackupApplierTest {
    private val mail = AppKey("com.example.mail", ".Main", ProfileKind.Personal)
    private val pwaKey = ShortcutKey("com.example.browser", "pwa-1", ProfileKind.Personal)
    private val oldKey = ShortcutKey("com.example.browser", "pwa-old", ProfileKind.Personal)
    private val reports = mutableListOf<Pair<ShortcutKey, Set<String>>>()

    private fun applier(store: InMemoryBackupLibraryStore) =
        ListedShortcutBackupApplier(store) { key, pinned -> reports += key to pinned }

    @Test
    fun `a restored PWA lands in the registry, favourites, its folder and its label`() = runBlocking {
        val store = InMemoryBackupLibraryStore(favourites = listOf(FavouriteItem.App(mail)))
        applier(store).apply(
            listOf(
                ListedShortcut(
                    packageName = pwaKey.packageName,
                    shortcutId = pwaKey.shortcutId,
                    profileKind = BackupProfileKind.PERSONAL,
                    favouriteOrder = 0,
                    folder = ListedShortcutFolder(name = "Reading", order = 1, memberOrder = 0),
                    customLabel = "News",
                ),
            ),
        )
        assertEquals(listOf(pwaKey), store.listedShortcuts.first())
        assertEquals(
            listOf(FavouriteItem.Shortcut(pwaKey), FavouriteItem.App(mail)),
            store.favourites.first().filterNot { it is FavouriteItem.Folder },
        )
        val folder = store.folders.first().single()
        assertEquals("Reading", folder.name)
        assertEquals(listOf(FolderMember.Shortcut(pwaKey)), folder.members)
        assertEquals(
            listOf(CustomLabel(LibraryTarget.Shortcut(pwaKey), "News")),
            store.customLabels.first(),
        )
        assertEquals(listOf(pwaKey to setOf("pwa-1")), reports)
    }

    @Test
    fun `a shortcut the file no longer lists is removed from the list everywhere`() = runBlocking {
        val store = InMemoryBackupLibraryStore(
            favourites = listOf(FavouriteItem.Shortcut(oldKey), FavouriteItem.App(mail)),
            folders = listOf(Folder(7, "Reading", listOf(FolderMember.Shortcut(oldKey)))),
            labels = listOf(CustomLabel(LibraryTarget.Shortcut(oldKey), "Old news")),
        )
        store.listedShortcutsState.value = listOf(oldKey)
        applier(store).apply(emptyList())
        assertTrue(store.listedShortcuts.first().isEmpty())
        assertEquals(listOf(FavouriteItem.App(mail)), store.favourites.first())
        assertTrue(store.folders.first().isEmpty())
        assertTrue(store.customLabels.first().isEmpty())
        assertEquals(listOf(oldKey to emptySet<String>()), reports)
    }

    @Test
    fun `a record without placements takes the row, folder and label away but stays listed`() =
        runBlocking {
            val store = InMemoryBackupLibraryStore(
                favourites = listOf(FavouriteItem.Shortcut(pwaKey)),
                folders = listOf(
                    Folder(
                        7,
                        "Reading",
                        listOf(FolderMember.App(mail), FolderMember.Shortcut(pwaKey)),
                    ),
                ),
                labels = listOf(CustomLabel(LibraryTarget.Shortcut(pwaKey), "News")),
            )
            store.listedShortcutsState.value = listOf(pwaKey)
            applier(store).apply(
                listOf(
                    ListedShortcut(
                        packageName = pwaKey.packageName,
                        shortcutId = pwaKey.shortcutId,
                        profileKind = BackupProfileKind.PERSONAL,
                    ),
                ),
            )
            assertEquals(listOf(pwaKey), store.listedShortcuts.first())
            assertTrue(store.favourites.first().none { it is FavouriteItem.Shortcut })
            assertEquals(
                listOf(FolderMember.App(mail)),
                store.folders.first().single().members,
            )
            assertTrue(store.customLabels.first().isEmpty())
        }

    @Test
    fun `a shortcut joins an existing app folder at its member position`() = runBlocking {
        val notes = AppKey("com.example.notes", ".Main", ProfileKind.Personal)
        val store = InMemoryBackupLibraryStore(
            favourites = listOf(FavouriteItem.Folder(7)),
            folders = listOf(
                Folder(7, "Reading", listOf(FolderMember.App(mail), FolderMember.App(notes))),
            ),
        )
        applier(store).apply(
            listOf(
                ListedShortcut(
                    packageName = pwaKey.packageName,
                    shortcutId = pwaKey.shortcutId,
                    profileKind = BackupProfileKind.PERSONAL,
                    folder = ListedShortcutFolder(name = "Reading", order = 0, memberOrder = 1),
                ),
            ),
        )
        assertEquals(
            listOf(FolderMember.App(mail), FolderMember.Shortcut(pwaKey), FolderMember.App(notes)),
            store.folders.first().single().members,
        )
    }
}
