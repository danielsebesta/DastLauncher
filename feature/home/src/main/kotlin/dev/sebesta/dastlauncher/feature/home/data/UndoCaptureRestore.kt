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

/*
 * Capturing an undo snapshot from what home already has, and writing it back through
 * [HomeLibrarySource] — the view model has no store, and must not gain one for undo (A3).
 * Capture happens before the destructive write, from the favourites/folders the view model is
 * already showing, so no extra store read can race the write.
 *
 * Profile mapping is fail-closed in both directions. A stored Private entry (which the store
 * refuses to write, so it can only be a stale or foreign row) maps to the model's Private, so
 * UndoTracker refuses the whole snapshot rather than restoring around it. A clone is stored as
 * work, so a snapshot naming it says Work and restores to the same stored identity.
 *
 * Known gap, inherited from the model: a shortcut's custom label is not in the snapshot, and
 * removing a non-listed shortcut deletes its label, so undo restores the row without the label.
 * The listed-shortcut snapshot in the PWA work carries the label; see SPEC.md.
 */

/** The snapshot for deleting this folder, taken before the delete. */
fun Folder.toFolderDeletedAction(favourites: List<FavouriteItem>): PendingUndoAction.FolderDeleted =
    PendingUndoAction.FolderDeleted(
        folderId = id,
        name = name,
        members = members.map { it.toUndoTarget() },
        favouritePosition = favourites.indexOfFirst { it is FavouriteItem.Folder && it.id == id }
            .takeIf { it >= 0 },
    )

/**
 * The snapshot for removing [target] from favourites, taken before the removal, or null when it is
 * not a favourite. Folder memberships are recorded for a shortcut, whose removal unpins it from
 * every folder; an app's removal leaves its memberships alone, so none are recorded.
 */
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

/**
 * The snapshot for removing [app]'s favourite row, or null when it is not a favourite or is a
 * Private Space entry. Identity comes from [libraryKey], the same derivation every library write
 * uses, never re-derived here.
 */
fun favouriteRemovedAction(
    app: AppEntry,
    favourites: List<FavouriteItem>,
    folders: List<Folder>,
): PendingUndoAction.FavouriteRemoved? {
    if (app.profileKind == ProfileKind.Private) return null
    return favouriteRemovedAction(LibraryTarget.App(app.libraryKey()), favourites, folders)
}

/** [app] as a snapshot names it, or null for a Private Space entry, which is never snapshotted. */
fun AppEntry.undoModeEntry(): ModeEntry? =
    if (profileKind == ProfileKind.Private) null else libraryKey().toModeEntry()

/** The snapshot for hiding [entry] from [previousLevel] to [newLevel], taken before the write. */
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

/**
 * Writes undo snapshots back through the store. Every part is attempted even when one fails, so a
 * favourite row returns even if a folder it belonged to is gone for good; the result is false when
 * any part could not be put back, and the caller must not announce a clean restore then.
 * [onCommitted] is the bookkeeping for an action that stands, e.g. re-reporting pinned shortcuts.
 */
class LibraryUndoRestore(
    private val store: HomeLibrarySource,
    private val onCommitted: suspend (PendingUndoAction) -> Unit = {},
) : UndoRestorePort {
    override suspend fun restore(action: PendingUndoAction): Boolean = when (action) {
        is PendingUndoAction.FolderDeleted -> store.restoreFolder(
            folderId = action.folderId,
            name = action.name,
            members = action.members.map { it.toLibraryTarget() },
            favouriteIndex = action.favouritePosition,
        )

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
