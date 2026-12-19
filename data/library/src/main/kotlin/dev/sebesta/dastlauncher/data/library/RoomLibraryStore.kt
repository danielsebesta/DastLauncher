package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

@Suppress("TooManyFunctions")
internal class RoomLibraryStore(
    private val database: LibraryDatabase,
    private val ownPackageName: String,
) : LibraryStore {
    override val favourites: Flow<List<FavouriteItem>> =
        database.favouriteDao().observe().map { slots -> slots.map(FavouriteSlotEntity::toItem) }

    override val folders: Flow<List<Folder>> = combine(
        database.folderDao().observeFolders(),
        database.folderDao().observeMembers(),
        database.favouriteDao().observe(),
        ::assembleFolders,
    )

    override val customLabels: Flow<List<CustomLabel>> =
        database.customisationDao().observeLabels().map { rows -> rows.map(CustomLabelEntity::toCustomLabel) }

    // DastLauncher's own entry is never hidden, not even by a stale row written before this guard existed.
    override val hiddenApps: Flow<List<HiddenApp>> =
        database.customisationDao().observeHidden().map { rows ->
            rows.map(HiddenLevelEntity::toHiddenApp).filterNot { it.key.packageName == ownPackageName }
        }

    override val popupContent: Flow<List<PopupContentOverride>> =
        database.customisationDao().observePopupContent().map { rows ->
            rows.map(PopupContentEntity::toPopupContentOverride).filterNot { it.key.packageName == ownPackageName }
        }

    override val listedShortcuts: Flow<List<ShortcutKey>> =
        database.listedShortcutDao().observe().map { rows -> rows.map(ListedShortcutEntity::toKey) }

    override suspend fun addFavourite(target: LibraryTarget): Boolean = database.addFavourite(target)

    override suspend fun addListedShortcutFavourite(key: ShortcutKey): Boolean =
        database.addListedShortcutFavourite(key)

    override suspend fun removeListedShortcut(key: ShortcutKey): Boolean = database.removeListedShortcut(key)

    override suspend fun replaceListedShortcuts(keys: List<ShortcutKey>): Boolean =
        database.replaceListedShortcuts(keys)

    override suspend fun removeFavourite(target: LibraryTarget): Boolean = database.removeFavourite(target)

    override suspend fun moveFavourite(moved: FavouriteItem, anchor: FavouriteItem): Boolean =
        database.moveFavourite(moved, anchor)

    override suspend fun createFolder(name: String, member: LibraryTarget): Long? = database.createFolder(name, member)

    override suspend fun renameFolder(folderId: Long, name: String): Boolean = database.renameFolder(folderId, name)

    override suspend fun deleteFolder(folderId: Long): Boolean = database.deleteFolder(folderId)

    override suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean =
        database.addFolderMember(folderId, member)

    override suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean =
        database.removeFolderMember(folderId, member)

    override suspend fun moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean =
        database.moveFolderMember(folderId, member, toIndex)

    // The launcher's own entry can never be renamed or hidden: settings must stay reachable from the app list.
    override suspend fun rename(target: LibraryTarget, text: String): Boolean =
        if (target is LibraryTarget.App && target.key.packageName == ownPackageName) {
            false
        } else {
            database.rename(target, text)
        }

    override suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean =
        if (key.packageName == ownPackageName) false else database.setHiddenLevel(key, level)

    override suspend fun setPopupContent(key: AppKey, hidden: Set<PopupContentBlock>): Boolean =
        if (key.packageName == ownPackageName) false else database.setPopupContent(key, hidden)

    override suspend fun snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? = database.snapshotShortcut(key)

    override suspend fun restoreShortcut(snapshot: ShortcutSnapshot): Boolean = database.restoreShortcut(snapshot)

    override suspend fun insertFavouriteAt(target: LibraryTarget, index: Int): Boolean =
        database.insertFavouriteAt(target, index)

    override suspend fun insertFolderMemberAt(folderId: Long, member: LibraryTarget, index: Int): Boolean =
        database.insertFolderMemberAt(folderId, member, index)

    override suspend fun restoreFolder(
        folderId: Long,
        name: String,
        members: List<LibraryTarget>,
        favouriteIndex: Int?,
    ): Boolean = database.restoreFolder(folderId, name, members, favouriteIndex)
}
