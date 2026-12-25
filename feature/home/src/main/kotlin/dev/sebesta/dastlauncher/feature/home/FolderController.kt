package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.data.HomeFolderSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal class FolderController(
    private val source: HomeFolderSource,
    private val scope: CoroutineScope,
    private val onGone: (folderId: Long) -> Unit,
) {
    fun create(app: AppEntry, name: String) {
        scope.launch { source.createFolder(name, app) }
    }

    fun rename(folderId: Long, name: String) {
        scope.launch { source.renameFolder(folderId, name) }
    }

    fun delete(folderId: Long) {
        scope.launch { deleteNow(folderId) }
    }

    suspend fun deleteNow(folderId: Long): Boolean {
        val deleted = source.deleteFolder(folderId)
        onGone(folderId)
        return deleted
    }

    fun setMember(folderId: Long, app: AppEntry, member: Boolean) {
        scope.launch {
            if (member) source.addMember(folderId, app) else source.removeMember(folderId, app)
            if (source.folders.first().none { it.id == folderId }) onGone(folderId)
        }
    }

    fun removeShortcut(folderId: Long, key: ShortcutKey) {
        scope.launch {
            source.removeMember(folderId, key)
            if (source.folders.first().none { it.id == folderId }) onGone(folderId)
        }
    }

    fun move(folderId: Long, member: HomeFolderMember, onto: HomeFolderMember) {
        scope.launch {
            val folder = source.folders.first().firstOrNull { it.id == folderId } ?: return@launch
            val toIndex = folder.members.indexOfFirst(onto::isStoredAs)
            if (toIndex < 0) return@launch
            when (member) {
                is HomeFolderMember.App -> source.moveMember(folderId, member.entry, toIndex)
                is HomeFolderMember.Shortcut -> source.moveMember(folderId, member.shortcut.key, toIndex)
            }
        }
    }
}

private fun HomeFolderMember.isStoredAs(stored: FolderMember): Boolean = when (this) {
    is HomeFolderMember.App -> stored is FolderMember.App && entry.hasLibraryKey(stored.key)
    is HomeFolderMember.Shortcut -> stored is FolderMember.Shortcut && stored.key == shortcut.key
}
