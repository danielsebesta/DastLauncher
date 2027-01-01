package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutImage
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
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)? = null,
) {
    val ownPackageName = LocalContext.current.packageName
    val offered = content.actions(ownPackageName)
    Column(modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        AppSheetHeader(
            header = content.toHeader(ownPackageName),
            onActivate = { onEvent(AppPopupEvent.LaunchApp(content.entryId)) },
            onAppInfo = { onEvent(AppPopupEvent.AppInfo) },
            onUninstall = { onEvent(AppPopupEvent.Uninstall) }.takeIf { offered.contains(SheetAction.Uninstall) },
            onChangeIcon = { onOverlay(AppOverlay.ChangeIcon) }.takeIf { SheetAction.ChangeIcon in offered },
            icon = icon,
        )
        AppSheetFeedbackBlocks(
            content = content,
            onEvent = onEvent,
            onOverlay = onOverlay,
            notifications = notifications,
            nowMillis = nowMillis,
            loadShortcutIcon = loadShortcutIcon,
        )
        AppSheetExtras(content = content, widget = widget)
        AppSheetManagementSection(
            management = content.managementActions(ownPackageName),
            content = content,
            onEvent = onEvent,
            onOverlay = onOverlay,
        )
        AppSheetOptionGroups(
            content = content,
            offered = offered,
            ownPackageName = ownPackageName,
            onEvent = onEvent,
            onOverlay = onOverlay,
        )
    }
}

@Composable
private fun AppSheetFeedbackBlocks(
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
    notifications: (@Composable () -> Unit)?,
    nowMillis: Long,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)?,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    RetainedAnimatedVisibility(
        value = content.stateLine(),
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "app sheet state line",
    ) { currentLine ->
        StateLineRow(line = currentLine, onEvent = onEvent)
    }
    ShortcutBlock(
        section = content.shortcutSection(),
        onEvent = onEvent,
        onCreateChoices = { onOverlay(AppOverlay.CreateShortcut) },
        grouped = true,
        loadIcon = loadShortcutIcon,
    )
    AnimatedVisibility(
        visible = content.showsNotifications(),
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "app sheet notifications",
    ) {
        AppSheetNotifications(
            content = content,
            onEvent = onEvent,
            notifications = notifications,
            nowMillis = nowMillis,
        )
    }
}

@Composable
private fun AppSheetManagementSection(
    management: List<SheetAction>,
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay) -> Unit,
) {
    if (management.isEmpty()) return
    val first = management.firstOrNull { it == SheetAction.Favourite || it == SheetAction.ReorderFavourites }
    Column(
        Modifier.padding(horizontal = Spacing.Large).padding(top = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        if (first != null) {
            SegmentedCardGroup {
                item {
                    SheetOptionRow(
                        label = first.asItem().label,
                        icon = first.asItem().icon,
                        onClick = { onAppAction(first, content, onEvent, onOverlay) },
                    )
                }
            }
        }
        AppSheetActionGroup(
            actions = management - setOfNotNull(first),
            favouriteSelected = content.isFavourite,
            onAction = { onAppAction(it, content, onEvent, onOverlay) },
        )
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
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val shown = (cards.isNotEmpty() || notifications != null)
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "app sheet notification content",
    ) {
        Column(Modifier.fillMaxWidth()) {
            BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
            RetainedAnimatedVisibility(
                value = cards.takeIf { it.isNotEmpty() },
                enter = fadeIn(effects) + expandVertically(spatial),
                exit = fadeOut(effects) + shrinkVertically(spatial),
                label = "app sheet notification cards",
            ) { currentCards ->
                RowNotificationsBlock(
                    notifications = currentCards,
                    nowMillis = nowMillis,
                    onEvent = onEvent,
                    segmented = true,
                    showHeading = false,
                    replies = content.replies,
                    performed = content.performed,
                )
            }
            RetainedAnimatedVisibility(
                value = notifications,
                enter = fadeIn(effects) + expandVertically(spatial),
                exit = fadeOut(effects) + shrinkVertically(spatial),
                label = "app sheet notification access",
            ) { prompt ->
                prompt()
            }
        }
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

        SheetAction.ReorderFavourites -> onEvent(AppPopupEvent.ReorderFavourites)

        SheetAction.Edit -> onOverlay(AppOverlay.Edit)

        SheetAction.ChangeIcon -> onOverlay(AppOverlay.ChangeIcon)

        SheetAction.Hide -> onOverlay(AppOverlay.Hide)

        SheetAction.AddWidget -> onEvent(AppPopupEvent.AddWidget)

        SheetAction.ScreenTime -> onEvent(AppPopupEvent.OpenScreenTime)

        SheetAction.AppInfo -> onEvent(AppPopupEvent.AppInfo)

        SheetAction.Uninstall -> onEvent(AppPopupEvent.Uninstall)

        SheetAction.Rename,
        SheetAction.OpenApp,
        SheetAction.RemoveFromFolder,
        SheetAction.RemoveFromList,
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
