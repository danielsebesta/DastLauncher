package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification

/** What is held in memory while a Row popup is open. It is dropped, all of it, when the popup closes. */
internal data class RowPopupSession(
    val app: AppEntryId,
    val bounds: SourceBounds,
    val shortcuts: List<AppShortcut> = emptyList(),
    val notifications: List<RowNotification> = emptyList(),
    val notice: PopupNotice? = null,
    /** The shortcut ids of the app's package pinned in favourites or a folder; the pin buttons read it. */
    val pinnedIds: Set<String> = emptySet(),
    /** Notification keys whose typed reply is in flight; the card shows its sending state for them. */
    val sendingReplyKeys: Set<String> = emptySet(),
    /** The shortcut an unpin offered Undo for; null when there is nothing to undo. */
    val undoPinShortcut: String? = null,
) {
    override fun toString(): String =
        "RowPopupSession(shortcuts=${shortcuts.size}, notifications=${notifications.size}, " +
            "sendingReplies=${sendingReplyKeys.size}, notice=$notice)"
}
