package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.NotInterested
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ScreenTimeInfo
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actions
import dev.sebesta.dastlauncher.feature.apppopup.logic.headerTags
import dev.sebesta.dastlauncher.feature.apppopup.logic.managementActions
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutSection
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsAppSwitches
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
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
    replyFailed: Boolean = false,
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
            loadIcon = loadShortcutIcon,
        )
        if (content.showsNotifications()) {
            AppSheetNotifications(
                content = content,
                onEvent = onEvent,
                notifications = notifications,
                nowMillis = nowMillis,
                replyFailed = replyFailed,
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
        if (SheetAction.ScreenTime in offered) {
            ScreenTimeRow(content = content, onEvent = onEvent)
        }
        if (content.showsAppSwitches(ownPackageName)) {
            AppSheetAppSwitches(content = content, onEvent = onEvent, onOverlay = onOverlay)
        }
        if (content.isSuggestion) DontSuggestRow(onEvent = onEvent)
    }
}

/**
 * A suggested app leaves the Suggested apps rows for good from here, the non-gesture way to the row's swipe and
 * its TalkBack action (parity H5).
 */
@Composable
private fun DontSuggestRow(onEvent: (AppPopupEvent) -> Unit) {
    PopupRow(
        label = stringResource(R.string.apppopup_dont_suggest),
        click = RowClick(onClick = { onEvent(AppPopupEvent.DismissSuggestion) }),
        leading = { Icon(Icons.Outlined.NotInterested, contentDescription = null) },
    )
}

@Preview
@Composable
private fun DontSuggestRowPreview() {
    DastLauncherTheme {
        DontSuggestRow(onEvent = {})
    }
}

/** The "Popup content" entry and the per-app switches; never for the launcher's own or a Private Space entry. */
@Composable
private fun AppSheetAppSwitches(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
) {
    PopupRow(
        label = stringResource(R.string.apppopup_popup_content),
        click = RowClick(onClick = { onOverlay(AppOverlay.PopupContent) }),
        leading = { Icon(Icons.Filled.ViewList, contentDescription = null) },
    )
    AppSheetSwitches(content = content, onEvent = onEvent)
}

/**
 * The Screen time row (parity P8): opens the system's per-app usage screen for the package, and shows today's
 * usage minutes when access is granted. Without access the row offers "Grant usage access" instead of the
 * minutes; the row itself is left out entirely when the host has no system screen to open.
 */
@Composable
private fun ScreenTimeRow(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
) {
    val info = content.screenTime ?: return
    val minutes = info.minutesToday
    PopupRow(
        label = stringResource(R.string.apppopup_screen_time),
        click = RowClick(onClick = { onEvent(AppPopupEvent.OpenScreenTime) }),
        supporting = if (info.usageAccessGranted && minutes != null) {
            pluralStringResource(R.plurals.apppopup_screen_time_minutes, minutes, minutes)
        } else {
            null
        },
        leading = { Icon(Icons.Filled.Timer, contentDescription = null) },
        trailing = {
            if (!info.usageAccessGranted) {
                TextButton(onClick = { onEvent(AppPopupEvent.GrantUsageAccess) }) {
                    Text(text = stringResource(R.string.apppopup_grant_usage_access))
                }
            }
        },
    )
}

@Preview
@Composable
private fun ScreenTimeRowPreview() {
    DastLauncherTheme {
        ScreenTimeRow(
            content = sampleApp().copy(screenTime = ScreenTimeInfo(minutesToday = 42, usageAccessGranted = true)),
            onEvent = {},
        )
    }
}

@Composable
private fun AppSheetNotifications(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    notifications: (@Composable () -> Unit)?,
    nowMillis: Long,
    replyFailed: Boolean,
) {
    val cards = content.activeNotifications
    if (cards.isEmpty() && notifications == null) return
    Column(Modifier.fillMaxWidth()) {
        BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
        if (cards.isNotEmpty()) {
            RowNotificationsBlock(
                notifications = cards,
                nowMillis = nowMillis,
                onEvent = onEvent,
                segmented = true,
                showHeading = false,
                sendingKeys = content.sendingReplyKeys,
                replyFailed = replyFailed,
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

        SheetAction.ScreenTime -> onEvent(AppPopupEvent.OpenScreenTime)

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
