package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction

@Composable
internal fun ShortcutSheetHost(
    content: ShortcutSheetContent,
    environment: SheetEnvironment,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
) {
    var overlay by rememberSaveable(content.shortcutId) { mutableStateOf<ShortcutOverlay?>(null) }
    var namingFolder by rememberSaveable(content.shortcutId) { mutableStateOf(false) }
    PopupSheet(
        environment = environment.copy(notice = environment.notice.takeIf { overlay == null && !namingFolder }),
        onDismiss = onDismiss,
        onEvent = onEvent,
    ) {
        ShortcutPage(content = content, onDismiss = onDismiss, onEvent = onEvent, onOverlay = { overlay = it })
    }
    if (overlay != null) {
        PopupSheet(
            environment = environment.copy(notice = environment.notice.takeIf { !namingFolder }),
            onDismiss = {
                overlay = null
                namingFolder = false
            },
            onEvent = onEvent,
        ) {
            when (overlay) {
                ShortcutOverlay.Edit -> EditPage(
                    request = content.editRequest(),
                    onEvent = onEvent,
                    onCancel = { overlay = null },
                )

                ShortcutOverlay.Folders -> FolderPickerPage(
                    folders = content.folders,
                    onMembership = { folderId, member -> onEvent(AppPopupEvent.FolderMembership(folderId, member)) },
                    onNewFolder = { namingFolder = true },
                    onCancel = { overlay = null },
                )

                null -> Unit
            }
        }
    }
    if (namingFolder) {
        PopupSheet(environment = environment, onDismiss = { namingFolder = false }, onEvent = onEvent) {
            NewFolderPage(
                onCreate = { name ->
                    onEvent(AppPopupEvent.CreateFolder(name))
                    namingFolder = false
                },
                onCancel = { namingFolder = false },
            )
        }
    }
}

@Composable
private fun ShortcutPage(
    content: ShortcutSheetContent,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (ShortcutOverlay) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        SheetHeader(
            header = HeaderModel(
                title = content.shownName,
                subtitle = content.appName,
                profile = content.profile,
                profileLabel = content.profileLabel,
            ),
            onClose = onDismiss,
            onActivate = { onEvent(AppPopupEvent.LaunchShortcut(content.shortcutId)) },
            icon = { LetterIcon(label = content.shownName, profile = content.profile) },
        )
        BlockHeading(text = stringResource(R.string.apppopup_heading_actions))
        ActionBlock(
            items = shortcutActionItems(content.appName),
            onAction = { action -> onShortcutAction(action, onEvent, onOverlay) },
        )
    }
}

private fun onShortcutAction(
    action: SheetAction,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (ShortcutOverlay) -> Unit,
) {
    when (action) {
        SheetAction.Rename -> onOverlay(ShortcutOverlay.Edit)

        SheetAction.Folder -> onOverlay(ShortcutOverlay.Folders)

        SheetAction.OpenApp -> onEvent(AppPopupEvent.OpenOwningApp)

        SheetAction.RemoveFromFavourites -> onEvent(AppPopupEvent.RemoveFromFavourites)

        SheetAction.Favourite,
        SheetAction.RemoveFavourite,
        SheetAction.ReorderFavourites,
        SheetAction.Edit,
        SheetAction.ChangeIcon,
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
