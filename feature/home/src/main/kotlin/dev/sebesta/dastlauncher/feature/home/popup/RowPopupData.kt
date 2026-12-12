package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import javax.inject.Inject
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as NotificationStoreSource

/**
 * Where the Row popup gets its blocks: the shortcut repository, and the notification store seen as the popup's
 * per-app card source.
 */
internal class RowPopupData(
    val shortcuts: ShortcutRepository,
    val notifications: RowNotificationsSource,
) {
    @Inject
    constructor(shortcuts: ShortcutRepository, store: NotificationStoreSource) :
        this(shortcuts, SheetNotifications(store))
}
