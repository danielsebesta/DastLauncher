package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.notifications.NotificationAccessExplanation
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.home.AppOptions
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.OptionsNotice
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.toHomeEvent
import dev.sebesta.dastlauncher.feature.home.toSheetContent
import dev.sebesta.dastlauncher.feature.home.toVisibility
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/** The app sheet of `:feature:apppopup`, opened by a long-press on a row, drawing the entry's real icon. */
@Composable
internal fun HomeAppSheet(
    options: AppOptions,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    notificationAccessGranted: Boolean = true,
    popupWidgets: PopupWidgets? = null,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
    loadShortcutIcon: (suspend (AppEntry, String, Int) -> Bitmap?)? = null,
) {
    val app = options.app
    // The popup's widget belongs to the app, not the activity: two entries of one package share it (W7).
    val widgetOwner = remember(app.id) {
        PopupWidgetOwner.App(app.id.packageName, app.id.profileSerial)
    }
    val hasPopupWidget = popupWidgets?.hasWidget(widgetOwner) == true
    val offersPopupWidget = popupWidgets?.offersWidgets(widgetOwner) == true
    val shortcutIcons = rememberShortcutIcons(app, loadShortcutIcon)
    var explanationShown by rememberSaveable(app.id) { mutableStateOf(false) }
    var cardDismissed by rememberSaveable(app.id) { mutableStateOf(false) }
    val notice = options.notice?.toPopupNotice()
    // The compact access prompt lives inside the sheet content now; home only tracks the explanation step and the
    // dismissal, so the prompt never reappears on Home by itself (notifications spec rule 2).
    val content = options.content.copy(
        notificationAccessOff = !notificationAccessGranted && !cardDismissed && !explanationShown,
        hasWidget = hasPopupWidget,
        publishesWidgets = offersPopupWidget,
    )
    val state = remember(content, thumbSide, notice) {
        AppPopupUiState(PopupPage.App(content), thumbSide, notice = notice)
    }
    AppPopupScreen(
        state = state,
        onEvent = { event ->
            when (event) {
                AppPopupEvent.AllowNotificationAccess -> explanationShown = true
                AppPopupEvent.DismissNotificationAccess -> cardDismissed = true
                AppPopupEvent.AddWidget -> popupWidgets?.openPicker(widgetOwner)
                else -> event.toHomeEvent(app)?.let(onEvent)
            }
        },
        widget = popupWidgets?.let { widgets -> { widgets.slot(widgetOwner) } },
        loadIconPackPreview = loadIconPackPreview,
        loadShortcutIcon = shortcutIcons,
        notifications = notificationAccessContent(
            shown = explanationShown,
            onNotNow = {
                explanationShown = false
                cardDismissed = true
            },
        ),
        appIcon = {
            AppIcon(
                id = app.id,
                label = app.label,
                size = AppSheetTokens.HeaderIcon,
                badge = when (app.profileKind) {
                    ProfileKind.Work, ProfileKind.Clone -> {
                        { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
                    }

                    ProfileKind.Private -> {
                        { ProfileBadge(painter = rememberVectorPainter(Icons.Outlined.Lock)) }
                    }

                    ProfileKind.Personal -> null
                },
            )
        },
    )
}

/** The notification-access explanation the sheet shows while [shown] holds, or null. */
@Composable
private fun notificationAccessContent(
    shown: Boolean,
    onNotNow: () -> Unit,
): (@Composable () -> Unit)? {
    if (!shown) return null
    val context = LocalContext.current
    return {
        NotificationAccessExplanation(
            onContinue = { context.openNotificationAccessSettings() },
            onOpenAccess = { context.openNotificationAccessSettings() },
            onOpenAppInfo = { context.openAppInfoSettings() },
            onNotNow = onNotNow,
        )
    }
}

@Composable
private fun OptionsNotice.toPopupNotice(): PopupNotice = when (this) {
    is OptionsNotice.VisibilityChanged -> PopupNotice.VisibilityChanged(level.toVisibility())
    OptionsNotice.ActionFailed -> PopupNotice.Failed(stringResource(R.string.home_options_action_failed))
    OptionsNotice.ReplyFailed -> PopupNotice.ReplyFailed
    OptionsNotice.PinFailed -> PopupNotice.PinFailed
    OptionsNotice.ShortcutUnpinned -> PopupNotice.RemovedFromFavourites
}

@Preview
@Composable
private fun HomeAppSheetPreview() {
    val app = PreviewData.entry("Messages", "M")
    DastLauncherTheme {
        HomeAppSheet(
            options = AppOptions(
                app,
                content = app.toSheetContent(
                    isFavourite = false,
                    isHomeApp = true,
                    shortcuts = emptyList(),
                ),
            ),
            thumbSide = ThumbSide.Right,
            onEvent = {},
        )
    }
}
