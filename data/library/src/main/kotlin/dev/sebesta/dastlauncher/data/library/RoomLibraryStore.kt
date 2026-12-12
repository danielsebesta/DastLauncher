package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

internal class RoomLibraryStore(
    private val database: LibraryDatabase,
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

    override val hiddenApps: Flow<List<HiddenApp>> =
        database.customisationDao().observeHidden().map { rows -> rows.map(HiddenLevelEntity::toHiddenApp) }

    override suspend fun addFavourite(target: LibraryTarget): Boolean = database.addFavourite(target)

    override suspend fun removeFavourite(target: LibraryTarget): Boolean = database.removeFavourite(target)

    override suspend fun moveFavourite(fromIndex: Int, toIndex: Int): Boolean =
        database.moveFavourite(fromIndex, toIndex)

    override suspend fun createFolder(name: String, member: LibraryTarget): Long? = database.createFolder(name, member)

    override suspend fun renameFolder(folderId: Long, name: String): Boolean = database.renameFolder(folderId, name)

    override suspend fun deleteFolder(folderId: Long): Boolean = database.deleteFolder(folderId)

    override suspend fun addFolderMember(folderId: Long, member: LibraryTarget): Boolean =
        database.addFolderMember(folderId, member)

    override suspend fun removeFolderMember(folderId: Long, member: LibraryTarget): Boolean =
        database.removeFolderMember(folderId, member)

    override suspend fun rename(target: LibraryTarget, text: String): Boolean = database.rename(target, text)

    override suspend fun setHiddenLevel(key: AppKey, level: HiddenLevel): Boolean = database.setHiddenLevel(key, level)
}
