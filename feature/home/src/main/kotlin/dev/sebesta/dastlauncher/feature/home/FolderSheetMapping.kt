package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.apps.hasLibraryKey
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.folderMembers
import dev.sebesta.dastlauncher.feature.home.ui.rowId
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember as SheetMember

internal fun AppIndex.toFolderSheet(
    folder: Folder,
    notifications: RowNotifications,
    shortcuts: Map<ShortcutKey, HomeShortcut> = emptyMap(),
): FolderSheetContent = FolderSheetContent(
    folderId = folder.id.toString(),
    name = folder.name,
    members = folderMembers(folder, shortcuts).map { it.toSheetMember(notifications) },
)

internal fun List<HomeFavourite>.folderShortcuts(): Map<String, HomeShortcut> = asSequence()
    .filterIsInstance<HomeFavourite.Folder>()
    .flatMap { it.members }
    .filterIsInstance<HomeFolderMember.Shortcut>()
    .associate { it.stableKey to it.shortcut }

internal fun AppIndex.appsForFolder(openFolder: Long?): List<AppSection> =
    if (openFolder == null) emptyList() else sections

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
        ownerName = shortcut.originLabel,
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
    preview = notifications.of(id)?.preview?.text?.replace('\n', ' '),
)
