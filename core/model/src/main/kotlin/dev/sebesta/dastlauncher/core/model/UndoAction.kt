package dev.sebesta.dastlauncher.core.model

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

data class UndoFolderMembership(
    val folderId: Long,
    val memberPosition: Int,
)

enum class UndoAnnouncementKind {
    FolderDeleted,
    AppHidden,
    FavouriteRemoved,
    SuggestionDismissed,

    ShortcutRemoved,
    FolderRestored,
    HiddenLevelRestored,
    FavouriteRestored,
    SuggestionRestored,
    ShortcutRestored,
}

enum class UndoRefusal {
    PrivateEntry,

    InvalidSnapshot,

    Disabled,
}

sealed interface PendingUndoAction {
    val announcementKind: UndoAnnouncementKind

    val restoredAnnouncementKind: UndoAnnouncementKind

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

    data class SuggestionDismissed(val entry: ModeEntry) : PendingUndoAction {
        override val announcementKind: UndoAnnouncementKind = UndoAnnouncementKind.SuggestionDismissed
        override val restoredAnnouncementKind: UndoAnnouncementKind = UndoAnnouncementKind.SuggestionRestored

        override fun toString(): String = "PendingUndoAction.SuggestionDismissed(profileKind=${entry.profileKind})"
    }
}
