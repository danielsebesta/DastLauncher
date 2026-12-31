package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentChoice
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState

internal data class RowPopupBlocks(
    val stateLine: StateLine?,
    val widget: Boolean,
    val notifications: List<RowNotification>,
    val accessPrompt: Boolean,
    val shortcuts: ShortcutSection,
) {
    val hasMoreThanCards: Boolean
        get() = widget || shortcuts != ShortcutSection.Hidden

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
    return RowPopupBlocks(
        stateLine = stateLine,
        widget = widget,
        notifications = cards.notifications,
        accessPrompt = cards.accessPrompt,
        shortcuts = shortcuts,
    )
}

internal fun RowPopupUiState.invitesWidget(hasWidgetSlot: Boolean): Boolean =
    hasWidgetSlot && content.publishesWidgets && content.popupContent.shows(PopupContentBlock.Widget)

private fun RowPopupUiState.notificationCards(choice: PopupContentChoice): NotificationCards {
    val allowed = choice.shows(PopupContentBlock.Notifications)
    val cards = if (content.workPaused || !allowed) emptyList() else notifications
    val accessPrompt = content.notificationAccessOff && !content.workPaused && allowed
    return NotificationCards(cards, accessPrompt)
}

private data class NotificationCards(
    val notifications: List<RowNotification>,
    val accessPrompt: Boolean,
)
