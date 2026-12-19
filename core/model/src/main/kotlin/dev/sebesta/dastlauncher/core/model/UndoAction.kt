package dev.sebesta.dastlauncher.core.model

/*
 * Undo instead of confirmation (queue item 11, left over in items 70/71):
 * deleting a folder, hiding an app and removing a favourite happen at once
 * and offer one undo for a short window, instead of asking first. This file
 * is the snapshot each of those actions needs to be reversed exactly; the
 * window and the single-pending rule live in [UndoTracker]. Pure model: no
 * storage, no clock, no strings. The Android layer applies and persists the
 * action immediately, shows the existing home snackbar, and on undo writes
 * the inverse from this snapshot. Expiry, replacement and dismissal commit:
 * the snapshot is dropped and the action stands.
 *
 * Privacy contract, fail-closed:
 * - A [ProfileKind.Private] entry is never stored in a snapshot. [UndoTracker]
 *   refuses any action that names one, whole, rather than redacting a member
 *   out of it: a redacted folder snapshot would restore a folder with a
 *   member silently missing, which is data loss dressed as undo. A refused
 *   action keeps whatever confirmation flow it has today.
 * - Snapshots are in-memory only. There is no serialisation and no
 *   backup-eligible form, so nothing here can reach a backup or a file, and
 *   process death simply ends the undo window with the action committed.
 * - Every [toString] is redacted to a kind and counts. Package names,
 *   shortcut ids and the folder name (user text, which could name anything)
 *   never print, so a snapshot cannot leak through a log line, an exception
 *   message or a test-failure message.
 */

/**
 * One app or pinned shortcut an undo snapshot names, mirroring what
 * `:data:library` stores as a folder member or a favourite row. [App] reuses
 * [ModeEntry], the backup-safe naming of an app; a shortcut needs its
 * published shortcut id, which is not an activity name, so it is its own type.
 */
sealed interface UndoTarget {
    val profileKind: ProfileKind

    data class App(val entry: ModeEntry) : UndoTarget {
        override val profileKind: ProfileKind get() = entry.profileKind

        override fun toString(): String = "UndoTarget.App(profileKind=$profileKind)"
    }

    data class Shortcut(
        val packageName: String,
        val shortcutId: String,
        override val profileKind: ProfileKind,
    ) : UndoTarget {
        override fun toString(): String = "UndoTarget.Shortcut(profileKind=$profileKind)"
    }
}

/**
 * One folder a removed favourite shortcut also belonged to, and the position
 * it held there. Removing a non-listed shortcut from favourites unpins it
 * from every folder (and deletes a folder it empties), so the slot alone
 * would not restore it exactly; the caller records each membership before
 * removing. Empty for apps and listed shortcuts, whose removal touches only
 * the favourite row.
 */
data class UndoFolderMembership(
    val folderId: Long,
    val memberPosition: Int,
)

/**
 * Which announcement the UI speaks for an undo event. A kind, never text:
 * the wording is a localised string resource, and whether it names the app
 * or folder is the UI's choice — safe either way, because a private entry
 * can never be in a snapshot. The offered kinds are announced with the
 * snackbar (a live region, so TalkBack hears that undo exists); the restored
 * kinds confirm the undo landed.
 */
enum class UndoAnnouncementKind {
    FolderDeleted,
    AppHidden,
    FavouriteRemoved,

    /**
     * A pinned/listed shortcut was removed. Its snapshot is the richer one
     * `:data:library` already captures (custom label, an emptied folder's
     * name and row), so it is not a [PendingUndoAction]; the kind lives here
     * so home has one announcement vocabulary for its one undo slot. Which
     * list it left — favourites, the alphabetical list, a folder — is the
     * caller's wording choice, not a separate kind.
     */
    ShortcutRemoved,
    FolderRestored,
    HiddenLevelRestored,
    FavouriteRestored,
    ShortcutRestored,
}

/** Why [UndoTracker] would not hold an action. The caller keeps its confirmation flow, or skips undo. */
enum class UndoRefusal {
    /** The snapshot names a Private Space entry, which is never stored. */
    PrivateEntry,

    /** The snapshot cannot restore exactly: blank identity, negative position, duplicates, a no-op hide. */
    InvalidSnapshot,

    /** The undo window is zero: undo is turned off. */
    Disabled,
}

/**
 * One destructive action that can still be taken back, with everything needed
 * to restore the exact prior state: identity, order and position, not just
 * "the same app somewhere". Constructing one stores nothing; only
 * [UndoTracker.offer] holds it, and only after refusing private or invalid
 * snapshots.
 */
sealed interface PendingUndoAction {
    /** Announced when the action is offered for undo. */
    val announcementKind: UndoAnnouncementKind

    /** Announced when the action has been undone. */
    val restoredAnnouncementKind: UndoAnnouncementKind

    /**
     * A deleted folder: its id, name and members in the user's order, and the
     * favourite row it occupied, or null when it had none. Restoring re-creates
     * the folder under the same id with the same members at the same row, so
     * nothing that pointed at the folder notices the detour.
     */
    data class FolderDeleted(
        val folderId: Long,
        val name: String,
        val members: List<UndoTarget>,
        val favouritePosition: Int?,
    ) : PendingUndoAction {
        override val announcementKind: UndoAnnouncementKind = UndoAnnouncementKind.FolderDeleted
        override val restoredAnnouncementKind: UndoAnnouncementKind = UndoAnnouncementKind.FolderRestored

        override fun toString(): String =
            "PendingUndoAction.FolderDeleted(members=${members.size}, favouritePosition=$favouritePosition)"
    }

    /**
     * A hidden app, with the level it had before. Restoring writes
     * [previousLevel] back, which is not always [HiddenLevel.Shown]: an app
     * that was search-only and is now hidden everywhere returns to
     * search-only, not to the list. [newLevel] is therefore never
     * [HiddenLevel.Shown] — that would be an unhide, which needs no undo —
     * and never equal to [previousLevel], which would be a no-op.
     */
    data class AppHidden(
        val entry: ModeEntry,
        val previousLevel: HiddenLevel,
        val newLevel: HiddenLevel,
    ) : PendingUndoAction {
        override val announcementKind: UndoAnnouncementKind = UndoAnnouncementKind.AppHidden
        override val restoredAnnouncementKind: UndoAnnouncementKind = UndoAnnouncementKind.HiddenLevelRestored

        override fun toString(): String =
            "PendingUndoAction.AppHidden(profileKind=${entry.profileKind}, " +
                "previousLevel=$previousLevel, newLevel=$newLevel)"
    }

    /**
     * A favourite row removed from [slotPosition], counting from the top of
     * the favourites block. Restoring inserts the row back at that slot,
     * pushing the rows below it down again, and re-joins every folder in
     * [folderMemberships] at its recorded position.
     */
    data class FavouriteRemoved(
        val target: UndoTarget,
        val slotPosition: Int,
        val folderMemberships: List<UndoFolderMembership> = emptyList(),
    ) : PendingUndoAction {
        override val announcementKind: UndoAnnouncementKind = UndoAnnouncementKind.FavouriteRemoved
        override val restoredAnnouncementKind: UndoAnnouncementKind = UndoAnnouncementKind.FavouriteRestored

        override fun toString(): String =
            "PendingUndoAction.FavouriteRemoved(profileKind=${target.profileKind}, " +
                "slotPosition=$slotPosition, folderMemberships=${folderMemberships.size})"
    }
}
