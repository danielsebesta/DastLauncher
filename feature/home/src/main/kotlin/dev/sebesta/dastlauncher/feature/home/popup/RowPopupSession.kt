package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.data.shortcuts.AppShortcut
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification

internal data class RowPopupSession(
    val app: AppEntryId,
    val bounds: SourceBounds,
    val shortcuts: List<AppShortcut> = emptyList(),
    val notifications: List<RowNotification> = emptyList(),
    val notice: PopupNotice? = null,
    val pinnedIds: Set<String> = emptySet(),
    val replies: Map<String, ReplyStatus> = emptyMap(),
    val performed: Map<String, String> = emptyMap(),
    val shortcutsRead: Boolean = false,
    val hadNotifications: Boolean = false,
    val undoPinShortcut: String? = null,
) {
    override fun toString(): String =
        "RowPopupSession(shortcuts=${shortcuts.size}, notifications=${notifications.size}, " +
            "replies=${replies.size}, notice=$notice)"

    fun knows(notificationKey: String): Boolean =
        notificationKey in replies || notificationKey in performed || notifications.any { it.key == notificationKey }
}

internal fun RowPopupSession?.changedFor(
    notificationKey: String,
    change: (RowPopupSession) -> RowPopupSession,
): RowPopupSession? = if (this != null && knows(notificationKey)) change(this) else this
