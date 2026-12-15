package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState

/** Which of the popup's blocks have something to show. Header and "More options" are always there. */
internal data class RowPopupBlocks(
    val stateLine: StateLine?,
    val widget: Boolean,
    val notifications: List<RowNotification>,
    val accessPrompt: Boolean,
    val shortcuts: ShortcutSection,
    /** Access is on, the app has no cards, and another block still shows: the "No notifications" line. */
    val notificationsEmpty: Boolean = false,
) {
    /** The "Nothing to show" line stands in for blocks 3 to 5, and a state line already explains an empty card. */
    val isEmpty: Boolean
        get() = stateLine == null && !widget && notifications.isEmpty() && !accessPrompt &&
            shortcuts == ShortcutSection.Hidden
}

internal fun RowPopupUiState.blocks(hasWidgetSlot: Boolean): RowPopupBlocks {
    val stateLine = content.stateLine()
    val choice = content.popupContent
    val widget = hasWidgetSlot && content.showsWidget() && choice.shows(PopupContentBlock.Widget)
    val cards = notificationCards(choice)
    val shortcuts = if (choice.shows(PopupContentBlock.Shortcuts)) {
        content.shortcutSection()
    } else {
        ShortcutSection.Hidden
    }
    val empty = stateLine == null && !widget && cards.notifications.isEmpty() && !cards.accessPrompt &&
        shortcuts == ShortcutSection.Hidden
    return RowPopupBlocks(
        stateLine = stateLine,
        widget = widget,
        notifications = cards.notifications,
        accessPrompt = cards.accessPrompt,
        shortcuts = shortcuts,
        notificationsEmpty = cards.emptyLine && !empty,
    )
}

/** The notification block and its access prompt as the popup-content choice leaves them (parity P9). */
private fun RowPopupUiState.notificationCards(choice: PopupContentChoice): NotificationCards {
    val allowed = choice.shows(PopupContentBlock.Notifications)
    // A Private Space app's popup keeps its notifications (rule 58); only paused work apps lose them.
    val cards = if (content.workPaused || !allowed) emptyList() else notifications
    // The notification-access card lives here and in Settings only, never in the long-press App sheet.
    val accessPrompt = content.notificationAccessOff && !content.workPaused && allowed
    val emptyLine = allowed && cards.isEmpty() && !accessPrompt && !content.workPaused
    return NotificationCards(cards, accessPrompt, emptyLine)
}

private data class NotificationCards(
    val notifications: List<RowNotification>,
    val accessPrompt: Boolean,
    val emptyLine: Boolean,
)
