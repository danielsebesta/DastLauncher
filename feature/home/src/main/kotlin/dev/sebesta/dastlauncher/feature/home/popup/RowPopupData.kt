package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationsSource
import dev.sebesta.dastlauncher.feature.home.ShortcutPins
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import dev.sebesta.dastlauncher.data.notifications.RowNotificationsSource as NotificationStoreSource

/**
 * The stored popup-content overrides, read once when a popup opens so a switched-off block is not loaded at all
 * (parity P9). Private Space entries store nothing, so they always read the default.
 */
internal fun interface PopupContentSource {
    suspend fun hiddenBlocks(app: AppEntry): Set<PopupContentBlock>
}

/**
 * Where the Row popup gets its blocks: the shortcut repository, the notification store seen as the popup's
 * per-app card source, and the pin writes a shortcut row asks for. [pins] and [popupContent] are null in tests
 * that do not pin or override.
 */
internal class RowPopupData(
    val shortcuts: ShortcutRepository,
    val notifications: RowNotificationsSource,
    val pins: ShortcutPins? = null,
    val popupContent: PopupContentSource? = null,
) {
    @Inject
    constructor(
        shortcuts: ShortcutRepository,
        store: NotificationStoreSource,
        pins: ShortcutPins,
        library: LibraryStore,
    ) : this(
        shortcuts,
        SheetNotifications(store),
        pins,
        PopupContentSource { app ->
            if (app.profileKind == ProfileKind.Private) {
                emptySet()
            } else {
                library.popupContent.first()
                    .firstOrNull { it.key == app.libraryKey() }
                    ?.hidden
                    .orEmpty()
            }
        },
    )
}
