package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Home's folders and their writes, kept by `:data:library`. */
internal class LibraryFolderSource @Inject constructor(private val store: LibraryStore) : HomeFolderSource {
    override val folders: Flow<List<Folder>> = store.folders

    override suspend fun createFolder(name: String, app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.createFolder(name, it) != null } ?: false

    override suspend fun renameFolder(folderId: Long, name: String): Boolean = store.renameFolder(folderId, name)

    override suspend fun deleteFolder(folderId: Long): Boolean = store.deleteFolder(folderId)

    override suspend fun addMember(folderId: Long, app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.addFolderMember(folderId, it) } ?: false

    override suspend fun removeMember(folderId: Long, app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.removeFolderMember(folderId, it) } ?: false

    override suspend fun moveMember(folderId: Long, app: AppEntry, toIndex: Int): Boolean =
        app.libraryTarget()?.let { store.moveFolderMember(folderId, it, toIndex) } ?: false

    override suspend fun createFolder(name: String, shortcut: ShortcutKey): Boolean =
        store.createFolder(name, LibraryTarget.Shortcut(shortcut)) != null

    override suspend fun addMember(folderId: Long, shortcut: ShortcutKey): Boolean =
        store.addFolderMember(folderId, LibraryTarget.Shortcut(shortcut))

    override suspend fun removeMember(folderId: Long, shortcut: ShortcutKey): Boolean =
        store.removeFolderMember(folderId, LibraryTarget.Shortcut(shortcut))

    override suspend fun moveMember(folderId: Long, shortcut: ShortcutKey, toIndex: Int): Boolean =
        store.moveFolderMember(folderId, LibraryTarget.Shortcut(shortcut), toIndex)
}
