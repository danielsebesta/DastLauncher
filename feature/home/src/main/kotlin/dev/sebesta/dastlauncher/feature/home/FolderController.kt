package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.data.HomeFolderSource
import dev.sebesta.dastlauncher.feature.home.data.folderApps
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The writes home makes to folders. Each runs in the ViewModel's scope, so it finishes even when the sheet that asked
 * for it is gone. [onGone] runs when a write left a folder deleted, so the sheet that showed it can close.
 */
internal class FolderController(
    private val source: HomeFolderSource,
    private val scope: CoroutineScope,
    private val index: () -> AppIndex,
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

    /**
     * Deletes and reports whether the write landed, keeping [onGone] semantics, so the caller can
     * capture an undo snapshot first and offer it only on success (wiring A4).
     */
    suspend fun deleteNow(folderId: Long): Boolean {
        val deleted = source.deleteFolder(folderId)
        onGone(folderId)
        return deleted
    }

    /** Removing the last member deletes the folder, and the sheet with it. */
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

    fun moveShortcut(folderId: Long, key: ShortcutKey, up: Boolean) {
        scope.launch {
            val folder = source.folders.first().firstOrNull { it.id == folderId } ?: return@launch
            val at = folder.members.indexOfFirst { it is FolderMember.Shortcut && it.key == key }
            val toIndex = at + if (up) -1 else 1
            if (at >= 0 && toIndex in folder.members.indices) source.moveMember(folderId, key, toIndex)
        }
    }

    /**
     * One place up or down among the apps the sheet shows. The neighbour decides where the app lands, so a member the
     * index no longer has never makes a move look like it did nothing.
     */
    fun move(folderId: Long, app: AppEntry, up: Boolean) {
        scope.launch {
            val folder = source.folders.first().firstOrNull { it.id == folderId } ?: return@launch
            val shown = index().folderApps(folder)
            val neighbour = shown.getOrNull(shown.indexOf(app) + if (up) -1 else 1) ?: return@launch
            val toIndex = folder.members.indexOfFirst { it is FolderMember.App && neighbour.hasLibraryKey(it.key) }
            if (toIndex >= 0) source.moveMember(folderId, app, toIndex)
        }
    }
}
