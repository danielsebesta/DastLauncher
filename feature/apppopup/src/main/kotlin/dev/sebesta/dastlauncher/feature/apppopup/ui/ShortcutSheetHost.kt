package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutActions

@Composable
internal fun ShortcutSheetHost(
    content: ShortcutSheetContent,
    environment: SheetEnvironment,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    icon: (@Composable () -> Unit)? = null,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
) {
    var overlay by rememberSaveable(content.shortcutId) { mutableStateOf<ShortcutOverlay?>(null) }
    var namingFolder by rememberSaveable(content.shortcutId) { mutableStateOf(false) }
    var iconOpenedFromEdit by rememberSaveable(content.shortcutId) { mutableStateOf(false) }
    PopupSheet(
        environment = environment.copy(notice = environment.notice.takeIf { overlay == null && !namingFolder }),
        onDismiss = onDismiss,
        onEvent = onEvent,
    ) {
        ShortcutPage(
            content = content,
            icon = icon,
            onDismiss = onDismiss,
            onEvent = onEvent,
            onOverlay = { overlay = it },
        )
    }
    RetainedSheet(overlay) { activeOverlay ->
        ShortcutOverlaySheet(
            overlay = activeOverlay,
            content = content,
            environment = environment.copy(notice = environment.notice.takeIf { !namingFolder }),
            onEvent = onEvent,
            icon = icon,
            loadIconPackPreview = loadIconPackPreview,
            onDismiss = {
                if (activeOverlay == ShortcutOverlay.ChangeIcon && iconOpenedFromEdit) {
                    overlay = ShortcutOverlay.Edit
                } else {
                    overlay = null
                    namingFolder = false
                    iconOpenedFromEdit = false
                }
            },
            onCancel = {
                overlay = null
                namingFolder = false
                iconOpenedFromEdit = false
            },
            onOpenIconPicker = {
                iconOpenedFromEdit = true
                overlay = ShortcutOverlay.ChangeIcon
            },
            onCloseIconPicker = {
                overlay = if (iconOpenedFromEdit) ShortcutOverlay.Edit else null
            },
            onNewFolder = { namingFolder = true },
        )
    }
    RetainedSheet(visible = namingFolder) {
        NewFolderSheet(
            environment = environment,
            onEvent = onEvent,
            onDismiss = { namingFolder = false },
        )
    }
}

@Composable
private fun ShortcutOverlaySheet(
    overlay: ShortcutOverlay,
    content: ShortcutSheetContent,
    environment: SheetEnvironment,
    onEvent: (AppPopupEvent) -> Unit,
    icon: (@Composable () -> Unit)?,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    onDismiss: () -> Unit,
    onCancel: () -> Unit,
    onOpenIconPicker: () -> Unit,
    onCloseIconPicker: () -> Unit,
    onNewFolder: () -> Unit,
) {
    PopupSheet(environment = environment, onDismiss = onDismiss, onEvent = onEvent) {
        ShortcutOverlayPage(
            overlay = overlay,
            content = content,
            onEvent = onEvent,
            onCancel = onCancel,
            onOpenIconPicker = onOpenIconPicker,
            onCloseIconPicker = onCloseIconPicker,
            onNewFolder = onNewFolder,
            loadIconPackPreview = loadIconPackPreview,
            icon = icon,
        )
    }
}

@Composable
private fun NewFolderSheet(
    environment: SheetEnvironment,
    onEvent: (AppPopupEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    PopupSheet(environment = environment, onDismiss = onDismiss, onEvent = onEvent) {
        NewFolderPage(
            onCreate = { name ->
                onEvent(AppPopupEvent.CreateFolder(name))
                onDismiss()
            },
            onCancel = onDismiss,
        )
    }
}

@Composable
private fun ShortcutOverlayPage(
    overlay: ShortcutOverlay?,
    content: ShortcutSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onCancel: () -> Unit,
    onOpenIconPicker: () -> Unit,
    onCloseIconPicker: () -> Unit,
    onNewFolder: () -> Unit,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    icon: (@Composable () -> Unit)?,
) {
    when (overlay) {
        ShortcutOverlay.Edit -> EditPage(
            request = content.editRequest(),
            onEvent = { event ->
                if (event == AppPopupEvent.ChangeIcon) onOpenIconPicker() else onEvent(event)
            },
            onCancel = onCancel,
            icon = icon,
        )

        ShortcutOverlay.ChangeIcon -> IconPickerPage(
            model = content.iconPicker,
            onChoose = { choice ->
                onEvent(AppPopupEvent.ChooseIcon(choice))
                onCloseIconPicker()
            },
            onCancel = onCloseIconPicker,
            loadPreview = loadIconPackPreview,
            icon = icon,
        )

        ShortcutOverlay.Folders -> FolderPickerPage(
            folders = content.folders,
            onMembership = { folderId, member -> onEvent(AppPopupEvent.FolderMembership(folderId, member)) },
            onNewFolder = onNewFolder,
            onCancel = onCancel,
        )

        null -> Unit
    }
}

@Composable
internal fun ShortcutPage(
    content: ShortcutSheetContent,
    icon: (@Composable () -> Unit)?,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (ShortcutOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        SheetHeader(
            header = HeaderModel(
                title = content.shownName,
                subtitle = content.appName.takeIf { it.isNotBlank() && it != content.shownName },
                profile = content.profile,
                profileLabel = content.profileLabel,
            ),
            onClose = onDismiss,
            onActivate = { onEvent(AppPopupEvent.LaunchShortcut(content.shortcutId)) },
            icon = {
                Box(Modifier.size(AppSheetTokens.HeaderIcon), contentAlignment = Alignment.Center) {
                    if (icon != null) {
                        icon()
                    } else {
                        LetterIcon(
                            label = content.shownName,
                            profile = content.profile,
                            size = AppSheetTokens.HeaderIcon,
                        )
                    }
                }
            },
        )
        val actions = shortcutActions(content)
        val groupActions = actions.filterNot {
            it == SheetAction.RemoveFromFolder || it == SheetAction.RemoveFromList
        }
        if (groupActions.isNotEmpty()) {
            BlockHeading(text = stringResource(R.string.apppopup_heading_actions))
            AppSheetActionGroup(
                actions = groupActions,
                favouriteSelected = content.isFavourite,
                appName = content.appName,
                onAction = { action -> onShortcutAction(action, onEvent, onOverlay) },
                modifier = Modifier.padding(horizontal = Spacing.Large),
            )
        }
        ShortcutOptionRows(
            actions = actions,
            onEvent = onEvent,
            onOverlay = onOverlay,
            modifier = Modifier
                .padding(horizontal = Spacing.Large)
                .padding(top = Spacing.Small),
        )
    }
}

@Composable
private fun ShortcutOptionRows(
    actions: List<SheetAction>,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (ShortcutOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasRemoveFromFolder = SheetAction.RemoveFromFolder in actions
    val hasRemoveFromList = SheetAction.RemoveFromList in actions
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        SegmentedCardGroup {
            item {
                ShortcutOptionRow(
                    label = stringResource(R.string.apppopup_change_icon),
                    icon = Icons.Outlined.Palette,
                    onClick = { onOverlay(ShortcutOverlay.ChangeIcon) },
                    opensSubmenu = true,
                )
            }
            if (hasRemoveFromFolder) {
                item {
                    ShortcutOptionRow(
                        label = stringResource(R.string.apppopup_remove_from_folder),
                        icon = Icons.Outlined.Folder,
                        onClick = { onEvent(AppPopupEvent.RemoveFromFolder) },
                    )
                }
            }
        }
        if (hasRemoveFromList) {
            SegmentedCardGroup {
                item {
                    ShortcutOptionRow(
                        label = stringResource(R.string.apppopup_remove_from_list),
                        icon = Icons.Filled.Delete,
                        onClick = { onEvent(AppPopupEvent.RemoveFromList) },
                        destructive = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortcutOptionRow(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    destructive: Boolean = false,
    opensSubmenu: Boolean = false,
) {
    SettingsNavigationRow(
        title = label,
        onClick = onClick,
        icon = rememberVectorPainter(icon),
        showChevron = opensSubmenu,
        destructive = destructive,
    )
}

private fun onShortcutAction(
    action: SheetAction,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (ShortcutOverlay) -> Unit,
) {
    when (action) {
        SheetAction.Edit -> onOverlay(ShortcutOverlay.Edit)

        SheetAction.Folder -> onOverlay(ShortcutOverlay.Folders)

        SheetAction.OpenApp -> onEvent(AppPopupEvent.OpenOwningApp)

        SheetAction.Favourite -> onEvent(AppPopupEvent.AddToFavourites)

        SheetAction.RemoveFavourite -> onEvent(AppPopupEvent.RemoveFromFavourites)

        SheetAction.RemoveFromFolder -> onEvent(AppPopupEvent.RemoveFromFolder)

        SheetAction.RemoveFromList -> onEvent(AppPopupEvent.RemoveFromList)

        SheetAction.Rename,
        SheetAction.ChangeIcon,
        SheetAction.ReorderFavourites,
        SheetAction.Hide,
        SheetAction.AddWidget,
        SheetAction.ScreenTime,
        SheetAction.AppInfo,
        SheetAction.Uninstall,
        SheetAction.EditMembers,
        SheetAction.DeleteFolder,
        -> Unit
    }
}

private fun ShortcutSheetContent.editRequest(): EditRequest = EditRequest(
    name = shownName,
    placeholder = systemLabel,
    iconLabel = shownName,
    profile = profile,
    profileLabel = profileLabel,
    hasCustomIcon = hasCustomIcon,
    maxLength = PopupMetrics.MAX_NAME_LENGTH,
)

@Preview(widthDp = 360)
@Composable
private fun ShortcutPagePreview() {
    DastLauncherTheme {
        ShortcutPage(
            content = ShortcutSheetContent(
                shortcutId = "preview-pwa",
                shownName = "Mastodon",
                systemLabel = "Mastodon",
                appName = "Browser",
                appEntryId = "browser",
                profile = ProfileKind.Personal,
                isFavourite = true,
                isListed = true,
                folders = listOf(FolderSummary(id = "1", name = "Web", containsTarget = true)),
            ),
            icon = null,
            onDismiss = {},
            onEvent = {},
            onOverlay = {},
        )
    }
}
