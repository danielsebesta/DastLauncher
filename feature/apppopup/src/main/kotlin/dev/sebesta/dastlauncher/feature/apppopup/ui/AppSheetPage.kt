package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actions
import dev.sebesta.dastlauncher.feature.apppopup.logic.headerTags
import dev.sebesta.dastlauncher.feature.apppopup.logic.managementActions
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutSection
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsNotifications
import dev.sebesta.dastlauncher.feature.apppopup.logic.stateLine

@Composable
internal fun AppSheetPage(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    notifications: (@Composable () -> Unit)? = null,
    nowMillis: Long = System.currentTimeMillis(),
) {
    val line = content.stateLine()
    val ownPackageName = LocalContext.current.packageName
    val offered = content.actions(ownPackageName)
    Column(modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        AppSheetHeader(
            header = content.toHeader(ownPackageName),
            onActivate = { onEvent(AppPopupEvent.LaunchApp(content.entryId)) },
            onAppInfo = { onEvent(AppPopupEvent.AppInfo) },
            onUninstall = if (offered.contains(SheetAction.Uninstall)) {
                { onEvent(AppPopupEvent.Uninstall) }
            } else {
                null
            },
            icon = icon,
        )
        if (line != null) StateLineRow(line = line, onEvent = onEvent)
        ShortcutBlock(
            section = content.shortcutSection(),
            onEvent = onEvent,
            onCreateChoices = { onOverlay(AppOverlay.CreateShortcut) },
            grouped = true,
        )
        if (content.showsNotifications()) {
            AppSheetNotifications(
                content = content,
                onEvent = onEvent,
                notifications = notifications,
                nowMillis = nowMillis,
            )
        }
        AppSheetExtras(content = content, onEvent = onEvent, widget = widget)
        val management = content.managementActions(ownPackageName)
        if (management.isNotEmpty()) {
            BlockHeading(text = stringResource(R.string.apppopup_heading_actions))
            AppSheetActionGroup(
                actions = management,
                favouriteSelected = content.isFavourite,
                onAction = { onAppAction(it, content, onEvent, onOverlay) },
                modifier = Modifier.padding(horizontal = Spacing.Large),
            )
        }
        if (SheetAction.ChangeIcon in offered) {
            PopupRow(
                label = stringResource(R.string.apppopup_change_icon),
                click = RowClick(onClick = { onOverlay(AppOverlay.ChangeIcon) }),
                leading = { Icon(Icons.Filled.Palette, contentDescription = null) },
            )
        }
    }
}

@Composable
private fun AppSheetNotifications(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    notifications: (@Composable () -> Unit)?,
    nowMillis: Long,
) {
    val cards = content.activeNotifications
    val prompt = content.notificationAccessOff
    if (!prompt && cards.isEmpty() && notifications == null) return
    Column(Modifier.fillMaxWidth()) {
        BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
        if (prompt) {
            NotificationAccessPrompt(
                onAllow = { onEvent(AppPopupEvent.AllowNotificationAccess) },
                onDismiss = { onEvent(AppPopupEvent.DismissNotificationAccess) },
                modifier = Modifier.padding(horizontal = Spacing.Large),
            )
        }
        if (cards.isNotEmpty()) {
            RowNotificationsBlock(
                notifications = cards,
                nowMillis = nowMillis,
                onEvent = onEvent,
                segmented = true,
                showHeading = false,
            )
        }
        notifications?.invoke()
    }
}

internal fun AppSheetContent.toHeader(ownPackageName: String): HeaderModel = HeaderModel(
    title = shownName,
    subtitle = systemLabel.takeIf { it.isNotBlank() && it != shownName },
    profile = profile,
    profileLabel = profileLabel,
    tags = headerTags(ownPackageName),
)

private fun onAppAction(
    action: SheetAction,
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
) {
    when (action) {
        SheetAction.Favourite -> onEvent(AppPopupEvent.Favourite(content.entryId, add = true))

        SheetAction.RemoveFavourite -> onEvent(AppPopupEvent.Favourite(content.entryId, add = false))

        SheetAction.Folder -> onOverlay(AppOverlay.Folders)

        SheetAction.Edit -> onOverlay(AppOverlay.Edit)

        SheetAction.ChangeIcon -> onOverlay(AppOverlay.ChangeIcon)

        SheetAction.Hide -> onOverlay(AppOverlay.Hide)

        SheetAction.AddWidget -> onEvent(AppPopupEvent.AddWidget)

        SheetAction.AppInfo -> onEvent(AppPopupEvent.AppInfo)

        SheetAction.Uninstall -> onEvent(AppPopupEvent.Uninstall)

        SheetAction.Rename,
        SheetAction.OpenApp,
        SheetAction.RemoveFromFavourites,
        SheetAction.EditMembers,
        SheetAction.DeleteFolder,
        -> Unit
    }
}

@Preview
@Composable
private fun AppSheetPagePreview() {
    DastLauncherTheme {
        AppSheetPage(content = sampleApp(), onEvent = {}, onOverlay = {})
    }
}
