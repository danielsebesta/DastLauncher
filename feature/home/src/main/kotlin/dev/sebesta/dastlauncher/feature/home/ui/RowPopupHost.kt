package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.launch.currentLaunchIcons
import dev.sebesta.dastlauncher.core.ui.launch.iconInRow
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.RowPopup
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon

@Composable
internal fun RowPopupHost(
    popup: HomeRowPopup?,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    overFolder: Boolean = false,
    popupWidgets: PopupWidgets? = null,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> ShortcutRowIcon?)? = null,
) {
    var retained by remember { mutableStateOf(popup) }
    if (popup != null) retained = popup.copy(ui = popup.ui.copy(overCard = overFolder))
    val active = retained ?: return
    val app = active.app
    val widgetOwner = PopupWidgetOwner.App(app.id.packageName, app.id.profileSerial)
    val takesWidgets = app.profileKind != ProfileKind.Private
    val state = if (popupWidgets != null) {
        active.ui.copy(
            content = active.ui.content.copy(
                hasWidget = popupWidgets.hasWidget(widgetOwner),
                publishesWidgets = takesWidgets && popupWidgets.offersWidgets(),
            ),
        )
    } else {
        active.ui
    }
    RowPopup(
        state = state,
        onEvent = { event ->
            if (event == AppPopupEvent.AddWidget) {
                popupWidgets?.openPicker?.invoke(widgetOwner)
            } else {
                event.toHomeEvent(active)?.let(onEvent)
            }
        },
        modifier = modifier,
        visible = popup != null,
        onExit = { if (popup == null) retained = null },
        icon = {
            AppIcon(id = app.id, label = app.label, size = Sizes.AppIcon)
        },
        widget = if (state.content.popupContent.shows(PopupContentBlock.Widget)) {
            popupWidgets?.let { widgets -> { widgets.slot(widgetOwner) } }
        } else {
            null
        },
        rowIcon = rememberRowIcon(active),
        loadShortcutIcon = rememberShortcutIcons(app, loadShortcutIcon),
    )
}

@Composable
private fun rememberRowIcon(popup: HomeRowPopup): () -> Rect? {
    val icons = currentLaunchIcons()
    val row = with(popup.bounds) { Rect(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat()) }
    return remember(icons, popup.app.id, row) { { icons?.iconInRow(popup.app.id, row) } }
}

private fun AppPopupEvent.toHomeEvent(popup: HomeRowPopup): HomeEvent? = when (this) {
    AppPopupEvent.Close -> HomeEvent.RowPopupDismissed

    is AppPopupEvent.LaunchApp,
    AppPopupEvent.OpenSuspended,
    AppPopupEvent.RestoreArchived,
    -> HomeEvent.AppLaunchRequested(popup.app, popup.bounds)

    AppPopupEvent.MoreOptions -> HomeEvent.AppOptionsRequested(popup.app)

    AppPopupEvent.SetAsHome -> HomeEvent.SetAsHomeRequested

    AppPopupEvent.TurnOnWork -> HomeEvent.WorkAppsPausedChanged(paused = false)

    is AppPopupEvent.LaunchShortcut,
    is AppPopupEvent.PinShortcut,
    AppPopupEvent.Undo,
    is AppPopupEvent.Snooze,
    is AppPopupEvent.RuleChanged,
    is AppPopupEvent.OpenNotification,
    is AppPopupEvent.DismissNotification,
    is AppPopupEvent.ClearNotifications,
    is AppPopupEvent.NotificationAction,
    is AppPopupEvent.ReplyNotification,
    AppPopupEvent.DismissNotice,
    -> HomeEvent.RowPopupEvent(this)

    else -> null
}
