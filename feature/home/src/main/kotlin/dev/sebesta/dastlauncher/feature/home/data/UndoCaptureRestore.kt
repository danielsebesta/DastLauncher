package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.PendingUndoAction
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.UndoFolderMembership
import dev.sebesta.dastlauncher.core.model.UndoTarget
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.UndoRestorePort
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

fun Folder.toFolderDeletedAction(favourites: List<FavouriteItem>): PendingUndoAction.FolderDeleted =
    PendingUndoAction.FolderDeleted(
        folderId = id,
        name = name,
        members = members.map { it.toUndoTarget() },
        favouritePosition = favourites.indexOfFirst { it is FavouriteItem.Folder && it.id == id }
            .takeIf { it >= 0 },
    )

fun favouriteRemovedAction(
    target: LibraryTarget,
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
): PendingUndoAction.FavouriteRemoved? {
    val slot = favourites.indexOfFirst { it.matches(target) }
    if (slot < 0) return null
    val memberships = if (target is LibraryTarget.Shortcut) {
        folders.mapNotNull { folder ->
            val position = folder.members.indexOfFirst {
                it is FolderMember.Shortcut && it.key == target.key
            }
            if (position < 0) null else UndoFolderMembership(folder.id, position)
        }
    } else {
        emptyList()
    }
    return PendingUndoAction.FavouriteRemoved(
        target = target.toUndoTarget(),
        slotPosition = slot,
        folderMemberships = memberships,
    )
}

fun favouriteRemovedAction(
    app: AppEntry,
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
): PendingUndoAction.FavouriteRemoved? {
    if (app.profileKind == ProfileKind.Private) return null
    return favouriteRemovedAction(LibraryTarget.App(app.libraryKey()), favourites, folders)
}

fun AppEntry.undoModeEntry(): ModeEntry? =
    if (profileKind == ProfileKind.Private) null else libraryKey().toModeEntry()

fun appHiddenAction(
    entry: ModeEntry,
    previousLevel: HiddenLevel,
    newLevel: HiddenLevel,
): PendingUndoAction.AppHidden =
    PendingUndoAction.AppHidden(entry = entry, previousLevel = previousLevel, newLevel = newLevel)

internal fun FolderMember.toUndoTarget(): UndoTarget = when (this) {
    is FolderMember.App -> UndoTarget.App(key.toModeEntry())

    is FolderMember.Shortcut -> UndoTarget.Shortcut(
        packageName = key.packageName,
        shortcutId = key.shortcutId,
        profileKind = key.profile.toModelProfile(),
    )
}

internal fun LibraryTarget.toUndoTarget(): UndoTarget = when (this) {
    is LibraryTarget.App -> UndoTarget.App(key.toModeEntry())

    is LibraryTarget.Shortcut -> UndoTarget.Shortcut(
        packageName = key.packageName,
        shortcutId = key.shortcutId,
        profileKind = key.profile.toModelProfile(),
    )
}

internal fun UndoTarget.toLibraryTarget(): LibraryTarget = when (this) {
    is UndoTarget.App -> LibraryTarget.App(entry.toAppKey())

    is UndoTarget.Shortcut -> LibraryTarget.Shortcut(
        ShortcutKey(packageName = packageName, shortcutId = shortcutId, profile = profileKind.toStoredProfile()),
    )
}

private fun FavouriteItem.matches(target: LibraryTarget): Boolean = when {
    this is FavouriteItem.App && target is LibraryTarget.App -> key == target.key
    this is FavouriteItem.Shortcut && target is LibraryTarget.Shortcut -> key == target.key
    else -> false
}

class LibraryUndoRestore(
    private val store: HomeLibrarySource,
    private val restoreSuggestion: suspend (AppKey) -> Unit = {},
    private val onCommitted: suspend (PendingUndoAction) -> Unit = {},
) : UndoRestorePort {
    override suspend fun restore(action: PendingUndoAction): Boolean = when (action) {
        is PendingUndoAction.FolderDeleted -> store.restoreFolder(
            folderId = action.folderId,
            name = action.name,
            members = action.members.map { it.toLibraryTarget() },
            favouriteIndex = action.favouritePosition,
        )

        is PendingUndoAction.SuggestionDismissed -> {
            restoreSuggestion(action.entry.toAppKey())
            true
        }

        is PendingUndoAction.AppHidden ->
            store.setHiddenLevel(action.entry.toAppKey(), action.previousLevel.toStoredLevel())

        is PendingUndoAction.FavouriteRemoved -> {
            val target = action.target.toLibraryTarget()
            var restored = store.insertFavouriteAt(target, action.slotPosition)
            for (membership in action.folderMemberships) {
                restored = store.insertFolderMemberAt(
                    folderId = membership.folderId,
                    member = target,
                    index = membership.memberPosition,
                ) && restored
            }
            restored
        }
    }

    override suspend fun committed(action: PendingUndoAction) = onCommitted(action)
}
