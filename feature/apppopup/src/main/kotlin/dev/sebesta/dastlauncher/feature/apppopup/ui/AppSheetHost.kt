package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

@Composable
internal fun AppSheetHost(
    content: AppSheetContent,
    environment: SheetEnvironment,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    notifications: (@Composable () -> Unit)? = null,
) {
    var overlay by remember(content.entryId) { mutableStateOf<AppOverlay?>(null) }
    var namingFolder by remember(content.entryId) { mutableStateOf(false) }
    val events = forwardClose(onDismiss, onEvent)
    val pageNotice = environment.notice.takeIf { overlay == null && !namingFolder }
    PopupSheet(environment = environment.copy(notice = pageNotice), onDismiss = onDismiss, onEvent = onEvent) {
        AppSheetPage(
            content = content,
            onEvent = events,
            onOverlay = { overlay = it },
            icon = icon,
            widget = widget,
            notifications = notifications,
        )
    }
    if (overlay != null) {
        val overlayNotice = environment.notice.takeIf { !namingFolder }
        PopupSheet(
            environment = environment.copy(notice = overlayNotice),
            onDismiss = {
                overlay = null
                namingFolder = false
            },
            onEvent = onEvent,
        ) {
            OverlayPage(
                overlay = overlay,
                content = content,
                onEvent = onEvent,
                onCancel = { overlay = null },
                onNewFolder = { namingFolder = true },
            )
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
private fun OverlayPage(
    overlay: AppOverlay?,
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onCancel: () -> Unit,
    onNewFolder: () -> Unit,
) {
    when (overlay) {
        AppOverlay.Edit -> EditPage(request = content.editRequest(), onEvent = onEvent, onCancel = onCancel)

        AppOverlay.Hide -> HidePage(
            current = content.visibility,
            onHide = { visibility ->
                onEvent(AppPopupEvent.Hide(visibility))
                onCancel()
            },
            onCancel = onCancel,
        )

        AppOverlay.Folders -> FolderPickerPage(
            folders = content.folders,
            onMembership = { folderId, member -> onEvent(AppPopupEvent.FolderMembership(folderId, member)) },
            onNewFolder = onNewFolder,
            onCancel = onCancel,
        )

        AppOverlay.CreateShortcut -> CreateShortcutPage(
            creations = content.creations,
            onCreate = { id ->
                onEvent(AppPopupEvent.CreateShortcut(id))
                onCancel()
            },
            onCancel = onCancel,
        )

        null -> Unit
    }
}

private fun AppSheetContent.editRequest(): EditRequest = EditRequest(
    name = shownName,
    placeholder = systemLabel,
    iconLabel = shownName,
    profile = profile,
    profileLabel = profileLabel,
    hasCustomIcon = hasCustomIcon,
    canChangeIcon = capabilities.changeIcon,
    maxLength = PopupMetrics.MAX_NAME_LENGTH,
)

private fun forwardClose(
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
): (AppPopupEvent) -> Unit = { event ->
    if (event == AppPopupEvent.Close) onDismiss() else onEvent(event)
}
