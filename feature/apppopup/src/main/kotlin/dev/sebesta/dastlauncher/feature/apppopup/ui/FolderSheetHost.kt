package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderMemberSwipe
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.commitFolderName
import dev.sebesta.dastlauncher.feature.apppopup.logic.visibleMembers

@Composable
internal fun FolderSheetHost(
    content: FolderSheetContent,
    environment: SheetEnvironment,
    onDismiss: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    widget: (@Composable () -> Unit)? = null,
    memberIcon: (@Composable (FolderMember) -> Unit)? = null,
    memberSwipe: FolderMemberSwipe? = null,
) {
    var editing by rememberSaveable(content.folderId) { mutableStateOf(false) }
    var renaming by rememberSaveable(content.folderId) { mutableStateOf(false) }
    var adding by rememberSaveable(content.folderId) { mutableStateOf(false) }
    var confirmingDelete by rememberSaveable(content.folderId) { mutableStateOf(false) }
    val topNotice = environment.notice.takeIf { !renaming && !adding && !confirmingDelete }
    CenteredPopup(
        title = content.name,
        environment = environment.copy(notice = topNotice),
        onClose = onDismiss,
        onEvent = onEvent,
        visible = visible,
        onExit = onExit,
    ) { reveal ->
        FolderPage(
            content = content,
            editing = editing,
            widget = widget,
            memberIcon = memberIcon,
            memberSwipe = memberSwipe,
            controls = FolderControls(
                onDismiss = reveal::close,
                onEvent = onEvent,
                onEditMembers = { editing = true },
                onDone = { editing = false },
                onRename = { renaming = true },
                onAddApps = { adding = true },
                onDelete = { confirmingDelete = true },
            ),
        )
    }
    FolderSheetDialogs(
        content = content,
        environment = environment,
        renaming = renaming,
        adding = adding,
        confirmingDelete = confirmingDelete,
        onDismissRename = { renaming = false },
        onDismissAdd = { adding = false },
        onDismissDelete = { confirmingDelete = false },
        onEvent = onEvent,
    )
}

@Composable
private fun FolderSheetDialogs(
    content: FolderSheetContent,
    environment: SheetEnvironment,
    renaming: Boolean,
    adding: Boolean,
    confirmingDelete: Boolean,
    onDismissRename: () -> Unit,
    onDismissAdd: () -> Unit,
    onDismissDelete: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
) {
    if (renaming) {
        PopupSheet(environment = environment, onDismiss = onDismissRename, onEvent = onEvent) {
            FolderRenamePage(
                name = content.name,
                onRename = { renamed ->
                    onEvent(AppPopupEvent.Rename(renamed))
                    onDismissRename()
                },
                onCancel = onDismissRename,
            )
        }
    }
    if (adding) {
        PopupSheet(environment = environment, onDismiss = onDismissAdd, onEvent = onEvent) {
            AddAppsPage(
                candidates = content.candidates,
                onMembership = { id, member -> onEvent(AppPopupEvent.CandidateMembership(id, member)) },
                onCancel = onDismissAdd,
            )
        }
    }
    if (confirmingDelete) {
        DeleteFolderDialog(
            onConfirm = {
                onDismissDelete()
                onEvent(AppPopupEvent.ConfirmDeleteFolder)
            },
            onDismiss = onDismissDelete,
        )
    }
}

@Composable
private fun FolderPage(
    content: FolderSheetContent,
    editing: Boolean,
    widget: (@Composable () -> Unit)?,
    memberIcon: (@Composable (FolderMember) -> Unit)?,
    memberSwipe: FolderMemberSwipe?,
    controls: FolderControls,
) {
    val count = visibleMembers(content.members).size
    Column(Modifier.fillMaxWidth().padding(bottom = Spacing.Large)) {
        SheetHeader(
            header = HeaderModel(title = content.name, subtitle = memberCountText(count)),
            onClose = controls.onDismiss,
            closeTint = MaterialTheme.colorScheme.onSurfaceVariant,
            icon = { PopupRowIcon(imageVector = Icons.Outlined.Folder, slot = Sizes.AppIcon) },
        )
        if (content.child == null && content.hasWidget && widget != null) {
            Column(
                Modifier.fillMaxWidth().heightIn(
                    max = windowSize().height * PopupMetrics.ROW_POPUP_WIDGET_FRACTION,
                ),
            ) {
                widget()
            }
        }
        FolderMemberBlock(
            members = content.members,
            editing = editing,
            onEvent = controls.onEvent,
            onAddApps = controls.onAddApps,
            onDone = controls.onDone,
            memberIcon = memberIcon,
            swipe = memberSwipe,
        )
        val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.unit.IntSize>()
        AnimatedVisibility(
            visible = !editing,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
        ) {
            Column(Modifier.fillMaxWidth()) {
                BlockHeading(
                    text = stringResource(R.string.apppopup_heading_actions),
                    style = MaterialTheme.typography.labelMedium,
                )
                ActionBlock(
                    items = folderActionItems(canAddWidget = content.canAddWidget),
                    onAction = { onFolderAction(it, controls) },
                )
            }
        }
    }
}

private fun onFolderAction(action: SheetAction, controls: FolderControls) {
    when (action) {
        SheetAction.Rename -> controls.onRename()

        SheetAction.EditMembers -> controls.onEditMembers()

        SheetAction.DeleteFolder -> controls.onDelete()

        SheetAction.AddWidget -> controls.onEvent(AppPopupEvent.AddWidget)

        SheetAction.Favourite,
        SheetAction.RemoveFavourite,
        SheetAction.Folder,
        SheetAction.ReorderFavourites,
        SheetAction.Edit,
        SheetAction.ChangeIcon,
        SheetAction.Hide,
        SheetAction.ScreenTime,
        SheetAction.AppInfo,
        SheetAction.Uninstall,
        SheetAction.OpenApp,
        SheetAction.RemoveFromFavourites,
        -> Unit
    }
}

@Composable
private fun FolderRenamePage(
    name: String,
    onRename: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val initial = name.take(PopupMetrics.MAX_FOLDER_NAME_LENGTH)
    var field by rememberSaveable(name, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initial, TextRange(0, initial.length)))
    }
    val commit = commitFolderName(field.text)
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_rename)),
            onClose = onCancel,
            takeFocus = false,
        )
        NameField(
            value = field,
            onValueChange = { field = it },
            placeholder = stringResource(R.string.apppopup_folder_name_prefill),
            maxLength = PopupMetrics.MAX_FOLDER_NAME_LENGTH,
            onDone = { commit?.let(onRename) },
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        )
        Button(
            onClick = { commit?.let(onRename) },
            enabled = commit != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
        ) {
            Text(text = stringResource(R.string.apppopup_done))
        }
    }
}
