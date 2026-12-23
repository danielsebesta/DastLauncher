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
    val undoPinShortcut: String? = null,
) {
    override fun toString(): String =
        "RowPopupSession(shortcuts=${shortcuts.size}, notifications=${notifications.size}, " +
            "replies=${replies.size}, notice=$notice)"
}
