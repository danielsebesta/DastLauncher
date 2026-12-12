package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.library.Folder
import kotlinx.coroutines.flow.Flow

/**
 * The folders on home's favourites, kept by `:data:library` with the favourites themselves. A Private Space entry is
 * refused, because nothing about it may be written. Removing a folder's last member deletes the folder.
 */
interface HomeFolderSource {
    /** Folders in favourite order; each folder's members run from top to bottom. */
    val folders: Flow<List<Folder>>

    /** Creates a folder with [app] as its first member and appends it to the favourites. False when refused. */
    suspend fun createFolder(name: String, app: AppEntry): Boolean

    suspend fun renameFolder(folderId: Long, name: String): Boolean

    /** The apps stay installed and stay in the app list; only the folder goes. */
    suspend fun deleteFolder(folderId: Long): Boolean

    suspend fun addMember(folderId: Long, app: AppEntry): Boolean

    suspend fun removeMember(folderId: Long, app: AppEntry): Boolean

    /** Moves the member to [toIndex], a position in the folder's current member list. */
    suspend fun moveMember(folderId: Long, app: AppEntry, toIndex: Int): Boolean
}
