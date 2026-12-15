package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowPopup
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeRowPopup

/** The Row popup over home, with the row's own icon in its header and its choices turned into home events. */
@Composable
internal fun RowPopupHost(
    popup: HomeRowPopup,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)? = null,
) {
    val app = popup.app
    RowPopup(
        state = popup.ui,
        onEvent = { event -> event.toHomeEvent(popup)?.let(onEvent) },
        modifier = modifier,
        icon = {
            AppIcon(id = app.id, label = app.label, size = Sizes.AppIcon)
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
