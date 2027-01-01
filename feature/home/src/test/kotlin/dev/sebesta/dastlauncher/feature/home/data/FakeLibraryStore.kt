package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.HiddenLevel
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update

internal class FakeLibraryStore(initial: List<FavouriteItem> = emptyList()) : LibraryStore {
    val items = MutableStateFlow(initial)

    val writes = mutableListOf<Pair<Boolean, LibraryTarget>>()

    override val favourites: Flow<List<FavouriteItem>> = items
    override val folders: Flow<List<Folder>> = flowOf(emptyList())
    override val customLabels: Flow<List<CustomLabel>> = flowOf(emptyList())
    override val hiddenApps: Flow<List<HiddenApp>> = flowOf(emptyList())
    override val popupContent: Flow<List<PopupContentOverride>> = flowOf(emptyList())
    override val listedShortcuts: Flow<List<ShortcutKey>> = flowOf(emptyList())

    override suspend fun addFavourite(target: LibraryTarget): Boolean {
        writes += true to target
        when (target) {
            is LibraryTarget.App -> items.update { current -> current + FavouriteItem.App(target.key) }
            is LibraryTarget.Shortcut -> items.update { current -> current + FavouriteItem.Shortcut(target.key) }
        }
        return true
    }

    override suspend fun removeFavourite(target: LibraryTarget): Boolean {
        writes += false to target
        when (target) {
            is LibraryTarget.App -> items.update { current ->
                current.filterNot { it == FavouriteItem.App(target.key) }
            }

            is LibraryTarget.Shortcut -> items.update { current ->
                current.filterNot { it == FavouriteItem.Shortcut(target.key) }
            }
        }
        return true
    }

    override suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean = false

    override suspend fun removeListedShortcut(key: ShortcutKey): Boolean = false

    override suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean = false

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
    override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = null

    override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = false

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
