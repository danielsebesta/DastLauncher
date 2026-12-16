package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupContentBlock
import dev.sebesta.dastlauncher.feature.apppopup.RowPopup
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup
import dev.sebesta.dastlauncher.feature.home.PopupWidgets

/**
 * The Row popup over home, with the row's own icon in its header and its choices turned into home events.
 * Keeps the last non-null [popup] composed until its exit transition completes so content never vanishes early.
 */
@Composable
internal fun RowPopupHost(
    popup: HomeRowPopup?,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    popupWidgets: PopupWidgets? = null,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)? = null,
) {
    var retained by remember { mutableStateOf(popup) }
    if (popup != null) retained = popup
    val active = retained ?: return
    val app = active.app
    // The popup's widget belongs to the app, not the activity: two rows of one package share it (W7).
    val widgetOwner = PopupWidgetOwner.App(app.id.packageName, app.id.profileSerial)
    val state = if (popupWidgets != null) {
        active.ui.copy(
            content = active.ui.content.copy(
                hasWidget = popupWidgets.hasWidget(widgetOwner),
                publishesWidgets = popupWidgets.offersWidgets(widgetOwner),
            ),
        )
    } else {
        active.ui
    }
    RowPopup(
        state = state,
        onEvent = { event -> event.toHomeEvent(active)?.let(onEvent) },
        modifier = modifier,
        visible = popup != null,
        onExit = { if (popup == null) retained = null },
        icon = {
            AppIcon(id = app.id, label = app.label, size = Sizes.AppIcon)
        },
        // A widget block the user switched off is neither drawn nor bound (parity P9).
        widget = if (state.content.popupContent.shows(PopupContentBlock.Widget)) {
            popupWidgets?.let { widgets -> { widgets.slot(widgetOwner) } }
        } else {
            null
        },
        loadShortcutIcon = rememberShortcutIcons(app, loadShortcutIcon),
    )
}

private fun AppPopupEvent.toHomeEvent(popup: HomeRowPopup): HomeEvent? = when (this) {
    AppPopupEvent.Close -> HomeEvent.RowPopupDismissed

    // Opening a suspended or archived app is how the system explains or restores it.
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
    is AppPopupEvent.OpenNotification,
    is AppPopupEvent.DismissNotification,
    is AppPopupEvent.ClearNotifications,
    is AppPopupEvent.NotificationAction,
    is AppPopupEvent.ReplyNotification,
    AppPopupEvent.DismissNotice,
    -> HomeEvent.RowPopupEvent(this)

    else -> null
}
