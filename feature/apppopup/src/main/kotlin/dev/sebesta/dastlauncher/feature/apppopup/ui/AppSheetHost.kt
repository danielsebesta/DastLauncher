package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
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
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
) {
    var overlay by rememberSaveable(content.entryId) { mutableStateOf<AppOverlay?>(null) }
    var namingFolder by rememberSaveable(content.entryId) { mutableStateOf(false) }
    var iconOpenedFromEdit by rememberSaveable(content.entryId) { mutableStateOf(false) }
    val events = forwardClose(onDismiss, onEvent)
    val pageNotice = environment.notice.takeIf { overlay == null && !namingFolder }
    PopupSheet(environment = environment.copy(notice = pageNotice), onDismiss = onDismiss, onEvent = onEvent) {
        AppSheetPage(
            content = content,
            onEvent = events,
            onOverlay = { next ->
                iconOpenedFromEdit = false
                overlay = next
            },
            icon = icon,
            widget = widget,
            notifications = notifications,
            loadShortcutIcon = environment.loadShortcutIcon,
        )
    }
    RetainedSheet(overlay) { shown ->
        AppSheetOverlay(
            overlay = shown,
            content = content,
            environment = environment,
            namingFolder = namingFolder,
            iconOpenedFromEdit = iconOpenedFromEdit,
            onEvent = onEvent,
            onOverlay = { overlay = it },
            onNamingFolder = { namingFolder = it },
            onIconFromEdit = { iconOpenedFromEdit = it },
            loadIconPackPreview = loadIconPackPreview,
            icon = icon,
        )
    }
    RetainedSheet(visible = namingFolder) {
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
private fun AppSheetOverlay(
    overlay: AppOverlay,
    content: AppSheetContent,
    environment: SheetEnvironment,
    namingFolder: Boolean,
    iconOpenedFromEdit: Boolean,
    onEvent: (AppPopupEvent) -> Unit,
    onOverlay: (AppOverlay?) -> Unit,
    onNamingFolder: (Boolean) -> Unit,
    onIconFromEdit: (Boolean) -> Unit,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    icon: (@Composable () -> Unit)?,
) {
    val overlayNotice = environment.notice.takeIf { !namingFolder }
    PopupSheet(
        environment = environment.copy(notice = overlayNotice),
        onDismiss = {
            if (overlay == AppOverlay.AdjustIcon) {
                onOverlay(if (iconOpenedFromEdit) AppOverlay.Edit else AppOverlay.ChangeIcon)
            } else if (overlay == AppOverlay.ChangeIcon && iconOpenedFromEdit) {
                onOverlay(AppOverlay.Edit)
            } else {
                onOverlay(null)
                onNamingFolder(false)
                onIconFromEdit(false)
            }
        },
        onEvent = onEvent,
    ) {
        OverlayPage(
            overlay = overlay,
            content = content,
            onEvent = onEvent,
            onCancel = { onOverlay(null) },
            onNewFolder = { onNamingFolder(true) },
            onOpenIconPicker = {
                onIconFromEdit(true)
                onOverlay(AppOverlay.ChangeIcon)
            },
            onAdjustIcon = {
                if (overlay == AppOverlay.Edit) onIconFromEdit(true)
                onOverlay(AppOverlay.AdjustIcon)
            },
            onCloseIconPicker = {
                val backToEdit = iconOpenedFromEdit
                onIconFromEdit(backToEdit)
                onOverlay(if (backToEdit) AppOverlay.Edit else null)
            },
            onCloseAdjusting = { onOverlay(if (iconOpenedFromEdit) AppOverlay.Edit else AppOverlay.ChangeIcon) },
            loadIconPackPreview = loadIconPackPreview,
            icon = icon,
        )
    }
}

@Composable
private fun OverlayPage(
    overlay: AppOverlay?,
    content: AppSheetContent,
    onEvent: (AppPopupEvent) -> Unit,
    onCancel: () -> Unit,
    onNewFolder: () -> Unit,
    onOpenIconPicker: () -> Unit,
    onAdjustIcon: () -> Unit,
    onCloseIconPicker: () -> Unit,
    onCloseAdjusting: () -> Unit,
    loadIconPackPreview: (suspend (String) -> Drawable?)?,
    icon: (@Composable () -> Unit)?,
) {
    when (overlay) {
        AppOverlay.Edit -> EditPage(
            request = content.editRequest(),
            onEvent = { event ->
                if (event == AppPopupEvent.ChangeIcon) onOpenIconPicker() else onEvent(event)
            },
            onCancel = onCancel,
            onAdjustIcon = onAdjustIcon,
            icon = icon,
        )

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

        AppOverlay.ChangeIcon, AppOverlay.AdjustIcon -> IconOverlayPage(
            adjusting = overlay == AppOverlay.AdjustIcon,
            model = content.iconPicker,
            onEvent = onEvent,
            onAdjust = onAdjustIcon,
            onClosePicker = onCloseIconPicker,
            onCloseAdjusting = onCloseAdjusting,
            loadPreview = loadIconPackPreview,
            icon = icon,
        )

        AppOverlay.CreateShortcut -> CreateShortcutPage(
            creations = content.creations,
            onCreate = { id ->
                onEvent(AppPopupEvent.CreateShortcut(id))
                onCancel()
            },
            onCancel = onCancel,
        )

        AppOverlay.PopupContent -> PopupContentPage(
            choice = content.popupContent,
            onChoice = { hidden -> onEvent(AppPopupEvent.SetPopupContent(hidden)) },
            onCancel = onCancel,
        )

        null -> Unit
    }
}

@Composable
private fun IconOverlayPage(
    adjusting: Boolean,
    model: IconPickerModel,
    onEvent: (AppPopupEvent) -> Unit,
    onAdjust: () -> Unit,
    onClosePicker: () -> Unit,
    onCloseAdjusting: () -> Unit,
    loadPreview: (suspend (String) -> Drawable?)?,
    icon: (@Composable () -> Unit)?,
) {
    if (adjusting) {
        AdjustIconPage(
            adjustment = model.adjustment,
            onAdjust = { onEvent(AppPopupEvent.AdjustIcon(it)) },
            onCancel = onCloseAdjusting,
            icon = icon,
        )
    } else {
        IconPickerPage(
            model = model,
            onChoose = { choice ->
                onEvent(AppPopupEvent.ChooseIcon(choice))
                onClosePicker()
            },
            onCancel = onClosePicker,
            onAdjust = onAdjust,
            loadPreview = loadPreview,
            icon = icon,
        )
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
    allowResetName = shownName != systemLabel,
    maxLength = PopupMetrics.MAX_NAME_LENGTH,
)

private fun forwardClose(
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
): (AppPopupEvent) -> Unit = { event ->
    if (event == AppPopupEvent.Close) onDismiss() else onEvent(event)
}
