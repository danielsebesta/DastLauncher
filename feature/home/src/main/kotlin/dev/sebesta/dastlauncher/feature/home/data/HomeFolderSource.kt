package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.Flow

interface HomeFolderSource {
    val folders: Flow<List<Folder>>

    suspend fun createFolder(name: String, app: AppEntry): Boolean

    suspend fun renameFolder(folderId: Long, name: String): Boolean

    suspend fun deleteFolder(folderId: Long): Boolean

    suspend fun addMember(folderId: Long, app: AppEntry): Boolean

    suspend fun removeMember(folderId: Long, app: AppEntry): Boolean

    suspend fun moveMember(folderId: Long, app: AppEntry, toIndex: Int): Boolean

    suspend fun createFolder(name: String, shortcut: ShortcutKey): Boolean

    suspend fun addMember(folderId: Long, shortcut: ShortcutKey): Boolean

    suspend fun removeMember(folderId: Long, shortcut: ShortcutKey): Boolean

    suspend fun moveMember(folderId: Long, shortcut: ShortcutKey, toIndex: Int): Boolean
}
