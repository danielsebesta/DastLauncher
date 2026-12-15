package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.home.ShortcutPins
import javax.inject.Inject
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as NotificationStoreSource

/**
 * Where the Row popup gets its blocks: the shortcut repository, the notification store seen as the popup's
 * per-app card source, and the pin writes a shortcut row asks for. [pins] is null in tests that do not pin.
 */
internal class RowPopupData(
    val shortcuts: ShortcutRepository,
    val notifications: RowNotificationsSource,
    val pins: ShortcutPins? = null,
) {
    @Inject
    constructor(shortcuts: ShortcutRepository, store: NotificationStoreSource, pins: ShortcutPins) :
        this(shortcuts, SheetNotifications(store), pins)
}
