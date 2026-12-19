package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Folders a test controls, kept with the favourites rows of [library] the way the store keeps them: a new folder is
 * appended to the rows, and a folder that loses its last member is gone. Private apps are refused.
 */
internal class FakeHomeFolderSource(private val library: FakeHomeLibrarySource) : HomeFolderSource {
    val stored = MutableStateFlow<List<Folder>>(emptyList())
    private var nextId = 1L

    override val folders: Flow<List<Folder>> = stored

    override suspend fun createFolder(name: String, app: AppEntry): Boolean {
        val trimmed = name.trim()
        if (app.profileKind == ProfileKind.Private || trimmed.isEmpty()) return false
        val id = nextId++
        stored.update { it + Folder(id, trimmed, listOf(app.member())) }
        library.rows.update { it + FavouriteItem.Folder(id) }
        return true
    }

    override suspend fun renameFolder(folderId: Long, name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || stored.value.none { it.id == folderId }) return false
        change(folderId) { it.copy(name = trimmed) }
        return true
    }

    override suspend fun deleteFolder(folderId: Long): Boolean {
        if (stored.value.none { it.id == folderId }) return false
        stored.update { folders -> folders.filterNot { it.id == folderId } }
        library.rows.update { it - FavouriteItem.Folder(folderId) }
        return true
    }

    override suspend fun addMember(folderId: Long, app: AppEntry): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        if (app.profileKind == ProfileKind.Private || app.member() in folder.members) return false
        change(folderId) { it.copy(members = it.members + app.member()) }
        return true
    }

    override suspend fun removeMember(folderId: Long, app: AppEntry): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        if (app.member() !in folder.members) return false
        if (folder.members.size == 1) return deleteFolder(folderId)
        change(folderId) { it.copy(members = it.members - app.member()) }
        return true
    }

    override suspend fun moveMember(folderId: Long, app: AppEntry, toIndex: Int): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        val members = folder.members.toMutableList()
        val from = members.indexOf(app.member())
        if (from < 0 || toIndex !in members.indices) return false
        members.add(toIndex, members.removeAt(from))
        change(folderId) { it.copy(members = members) }
        return true
    }

    override suspend fun createFolder(name: String, shortcut: ShortcutKey): Boolean {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return false
        val id = nextId++
        stored.update { it + Folder(id, trimmed, listOf(FolderMember.Shortcut(shortcut))) }
        library.rows.update { it + FavouriteItem.Folder(id) }
        return true
    }

    override suspend fun addMember(folderId: Long, shortcut: ShortcutKey): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        val member = FolderMember.Shortcut(shortcut)
        if (member in folder.members) return false
        change(folderId) { it.copy(members = it.members + member) }
        return true
    }

    override suspend fun removeMember(folderId: Long, shortcut: ShortcutKey): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        val member = FolderMember.Shortcut(shortcut)
        if (member !in folder.members) return false
        if (folder.members.size == 1) return deleteFolder(folderId)
        change(folderId) { it.copy(members = it.members - member) }
        return true
    }

    override suspend fun moveMember(folderId: Long, shortcut: ShortcutKey, toIndex: Int): Boolean {
        val folder = stored.value.firstOrNull { it.id == folderId } ?: return false
        val members = folder.members.toMutableList()
        val from = members.indexOf(FolderMember.Shortcut(shortcut))
        if (from < 0 || toIndex !in members.indices) return false
        members.add(toIndex, members.removeAt(from))
        change(folderId) { it.copy(members = members) }
        return true
    }

    private fun change(folderId: Long, transform: (Folder) -> Folder) =
        stored.update { folders -> folders.map { if (it.id == folderId) transform(it) else it } }

    private fun AppEntry.member() = FolderMember.App(libraryKey())
}
