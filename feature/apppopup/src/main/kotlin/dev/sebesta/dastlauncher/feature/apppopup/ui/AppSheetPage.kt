package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import dev.sebesta.dastlauncher.feature.apppopup.logic.headerTags
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutSection
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsNotifications
import dev.sebesta.dastlauncher.feature.apppopup.logic.showsWidget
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
) {
    val line = content.stateLine()
    val ownPackageName = LocalContext.current.packageName
    Column(modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        SheetHeader(
            header = content.toHeader(ownPackageName),
            onClose = { onEvent(AppPopupEvent.Close) },
            onActivate = { onEvent(AppPopupEvent.LaunchApp(content.entryId)) },
            icon = icon,
        )
        if (line != null) StateLineRow(line = line, onEvent = onEvent)
        if (content.showsWidget() && widget != null) widget()
        if (content.showsNotifications() && notifications != null) {
            BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
            notifications()
        }
        ShortcutBlock(
            section = content.shortcutSection(),
            onEvent = onEvent,
            onCreateChoices = { onOverlay(AppOverlay.CreateShortcut) },
        )
        BlockHeading(text = stringResource(R.string.apppopup_heading_actions))
        ActionBlock(
            items = appActionItems(content, ownPackageName),
            onAction = { onAppAction(it, content, onEvent, onOverlay) },
        )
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
