package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.home.ui.rowId

/**
 * What the Folder sheet and the App sheet's folder picker do. Which folder the sheet is open for lives in the view
 * model's state: [openFolder] reads it and [show] sets it.
 *
 * A folder deleted from under the sheet closes it (folders spec rule 3).
 */
internal class FolderCoordinator(
    private val appIndex: AppIndexRepository,
    private val writes: FolderController,
    private val launches: LaunchCoordinator,
    private val appSheet: AppSheetCoordinator,
    private val openFolder: () -> Long?,
    private val show: (Long?) -> Unit,
    private val shortcutMember: (String) -> HomeShortcut? = { null },
    private val launchShortcut: (HomeShortcut) -> Unit = {},
    private val openShortcutSheet: (HomeShortcut, Long) -> Unit = { _, _ -> },
    /** Deleting a folder goes through the view model, which captures the undo snapshot first. */
    private val onDeleteFolder: ((Long) -> Unit)? = null,
) {
    fun onEvent(event: HomeFolderEvent) {
        when (event) {
            is HomeFolderEvent.Opened -> {
                appSheet.close()
                show(event.folderId)
            }

            is HomeFolderEvent.Sheet -> openFolder()?.let { onSheetEvent(it, event.event) }

            is HomeFolderEvent.MembershipChanged -> writes.setMember(event.folderId, event.app, event.member)

            is HomeFolderEvent.Created -> writes.create(event.app, event.name)
        }
    }

    fun close() = show(null)

    /** The delete write itself, for the view model's capture → write → offer sequence. */
    suspend fun deleteNow(folderId: Long): Boolean = writes.deleteNow(folderId)

    /** The folder the write deleted, when it is the one the sheet shows. */
    fun gone(folderId: Long) {
        if (openFolder() == folderId) close()
    }

    @Suppress("CyclomaticComplexMethod")
    private fun onSheetEvent(folderId: Long, event: AppPopupEvent) {
        when (event) {
            AppPopupEvent.Close -> close()

            is AppPopupEvent.Rename -> writes.rename(folderId, event.name)

            is AppPopupEvent.MoveMember -> {
                val shortcut = shortcutMember(event.memberId)
                if (shortcut != null) {
                    writes.moveShortcut(folderId, shortcut.key, event.up)
                } else {
                    member(event.memberId)?.let { writes.move(folderId, it, event.up) }
                }
            }

            is AppPopupEvent.RemoveMember -> {
                val shortcut = shortcutMember(event.memberId)
                if (shortcut != null) {
                    writes.removeShortcut(folderId, shortcut.key)
                } else {
                    member(event.memberId)?.let { writes.setMember(folderId, it, false) }
                }
            }

            is AppPopupEvent.CandidateMembership ->
                member(event.entryId)?.let { writes.setMember(folderId, it, event.member) }

            AppPopupEvent.ConfirmDeleteFolder ->
                onDeleteFolder?.invoke(folderId) ?: writes.delete(folderId)

            is AppPopupEvent.OpenMember -> {
                val shortcut = shortcutMember(event.memberId)
                if (shortcut != null) {
                    openShortcutSheet(shortcut, folderId)
                } else {
                    member(event.memberId)?.let(appSheet::open)
                }
            }

            is AppPopupEvent.LaunchMember -> {
                val shortcut = shortcutMember(event.memberId)
                if (shortcut != null) {
                    close()
                    launchShortcut(shortcut)
                } else {
                    member(event.memberId)?.let { app ->
                        close()
                        launches.launch(app, bounds = null)
                    }
                }
            }

            else -> Unit
        }
    }

    private fun member(id: String): AppEntry? = appIndex.index.value.entries.firstOrNull { rowId(it.id) == id }
}
