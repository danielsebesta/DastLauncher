package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import kotlinx.coroutines.flow.Flow

@Suppress("TooManyFunctions")
interface LibraryStore {
    val favourites: Flow<List<FavouriteItem>>

    val folders: Flow<List<Folder>>

    val customLabels: Flow<List<CustomLabel>>

    val hiddenApps: Flow<List<HiddenApp>>

    val popupContent: Flow<List<PopupContentOverride>>

    val listedShortcuts: Flow<List<ShortcutKey>>

    suspend fun addFavourite(target: LibraryTarget): Boolean

    suspend fun removeFavourite(target: LibraryTarget): Boolean

    suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean

    suspend fun removeListedShortcut(key: ShortcutKey): Boolean

    suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean

    suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean

    suspend fun createFolder(name: String, member: LibraryTarget): Long?

    suspend fun renameFolder(folderId: Long, name: String): Boolean

    suspend fun deleteFolder(folderId: Long): Boolean

    suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean

    suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean

    suspend fun moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean

    suspend fun rename(target: LibraryTarget, text: String): Boolean

    suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean

    suspend fun setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean

    suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot?

    suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean

    suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean

    suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean

    suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean
}
