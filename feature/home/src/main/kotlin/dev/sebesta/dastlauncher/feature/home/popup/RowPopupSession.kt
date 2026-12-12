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
) {
    override fun toString(): String =
        "RowPopupSession(shortcuts=${shortcuts.size}, notifications=${notifications.size}, notice=$notice)"
}
