package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.home.ui.rowId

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
    private val onDeleteFolder: ((Long) -> Unit)? = null,
    private val onLaunchingMember: (AppEntry) -> Unit = {},
    private val memberPopup: MemberPopupCalls = MemberPopupCalls(),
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

    suspend fun deleteNow(folderId: Long): Boolean = writes.deleteNow(folderId)

    fun gone(folderId: Long) {
        if (openFolder() == folderId) close()
    }

    @Suppress("CyclomaticComplexMethod")
    private fun onSheetEvent(folderId: Long, event: AppPopupEvent) {
        when (event) {
            AppPopupEvent.Close -> close()

            is AppPopupEvent.Rename -> writes.rename(folderId, event.name)

            is AppPopupEvent.MoveMember -> move(folderId, event)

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
                    launchShortcut(shortcut)
                } else {
                    member(event.memberId)?.let { app ->
                        onLaunchingMember(app)
                        launches.launch(app, bounds = null)
                    }
                }
            }

            else -> onMemberPopupEvent(event)
        }
    }

    private fun onMemberPopupEvent(event: AppPopupEvent) {
        when (event) {
            is AppPopupEvent.OpenMemberPopup -> member(event.memberId)?.let { app ->
                memberPopup.open(app, event.row.toSourceBounds(), event.held)
            }

            AppPopupEvent.ReleaseMemberPopup -> memberPopup.release()

            AppPopupEvent.FoldMemberPopup -> memberPopup.fold()

            else -> Unit
        }
    }

    private fun move(folderId: Long, event: AppPopupEvent.MoveMember) {
        val member = memberOf(event.memberId) ?: return
        memberOf(event.ontoId)?.let { onto -> writes.move(folderId, member, onto) }
    }

    private fun memberOf(id: String): HomeFolderMember? =
        shortcutMember(id)?.let(HomeFolderMember::Shortcut) ?: member(id)?.let(HomeFolderMember::App)

    private fun member(id: String): AppEntry? = appIndex.index.value.entries.firstOrNull { rowId(it.id) == id }
}

private fun RowAnchor.toSourceBounds() = SourceBounds(left, top, right, bottom)
