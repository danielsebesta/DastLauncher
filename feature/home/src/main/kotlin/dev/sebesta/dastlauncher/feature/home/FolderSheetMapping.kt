package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.apppopup.AppCandidate
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.folderMembers
import dev.sebesta.dastlauncher.feature.home.ui.rowId
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember as SheetMember

/**
 * The Folder sheet for [folder] as the index has it now: its apps in the user's order, with hidden ones shown as such,
 * and every personal and work app as a candidate to add (app-popup rules 36 to 40).
 */
internal fun AppIndex.toFolderSheet(
    folder: Folder,
    notifications: RowNotifications,
    shortcuts: Map<ShortcutKey, HomeShortcut> = emptyMap(),
): FolderSheetContent {
    val members = folderMembers(folder, shortcuts)
    val memberApps = members.filterIsInstance<HomeFolderMember.App>().map { it.entry }
    return FolderSheetContent(
        folderId = folder.id.toString(),
        name = folder.name,
        members = members.map { it.toSheetMember(notifications) },
        candidates = entries.map { entry ->
            AppCandidate(
                id = rowId(entry.id),
                name = entry.label,
                profile = entry.profileKind,
                selected = entry in memberApps,
            )
        },
    )
}

/** The picker of the App sheet: every folder, with a check where [app] is already a member. */
internal fun List<Folder>.toSummaries(app: AppEntry): List<FolderSummary> = map { folder ->
    FolderSummary(
        id = folder.id.toString(),
        name = folder.name,
        containsTarget = folder.members.any { it is FolderMember.App && app.hasLibraryKey(it.key) },
    )
}

private fun HomeFolderMember.toSheetMember(notifications: RowNotifications): SheetMember = when (this) {
    is HomeFolderMember.App -> entry.toSheetMember(notifications)

    is HomeFolderMember.Shortcut -> SheetMember(
        id = shortcut.stableKey,
        name = shortcut.label,
        kind = SheetMember.Kind.Shortcut,
        profile = shortcut.profileKind,
        paused = shortcut.isProfilePaused,
    )
}

private fun AppEntry.toSheetMember(notifications: RowNotifications) = SheetMember(
    id = rowId(id),
    name = label,
    kind = SheetMember.Kind.App,
    profile = profileKind,
    paused = isProfilePaused,
    suspended = isSuspended,
    archived = isArchived,
    hidden = hiddenLevel != HiddenLevel.Shown,
    isNew = isNew,
    preview = notifications.of(id)?.preview?.text?.replace('\n', ' '),
)
