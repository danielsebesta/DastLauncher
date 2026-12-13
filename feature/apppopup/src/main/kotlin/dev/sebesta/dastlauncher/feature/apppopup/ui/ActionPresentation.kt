package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actions
import dev.sebesta.dastlauncher.feature.apppopup.logic.folderActions
import dev.sebesta.dastlauncher.feature.apppopup.logic.shortcutActions

@Composable
internal fun appActionItems(content: AppSheetContent, ownPackageName: String): List<ActionItem> =
    actionItems(content.actions(ownPackageName))

@Composable
internal fun shortcutActionItems(appName: String): List<ActionItem> = actionItems(shortcutActions(), appName)

@Composable
internal fun folderActionItems(): List<ActionItem> = actionItems(folderActions())

@Composable
private fun actionItems(actions: List<SheetAction>, appName: String = ""): List<ActionItem> {
    val items = ArrayList<ActionItem>(actions.size)
    for (action in actions) items += action.asItem(appName)
    return items
}

@Composable
internal fun SheetAction.asItem(appName: String = ""): ActionItem = ActionItem(
    action = this,
    label = if (this == SheetAction.OpenApp) {
        stringResource(R.string.apppopup_open_app_sheet, appName)
    } else {
        stringResource(labelId())
    },
    icon = icon(),
)

/** One-line tile label. Favourite stays one word; the filled star carries whether it is already on. */
@Composable
internal fun SheetAction.tileLabel(): String = when (this) {
    SheetAction.Favourite, SheetAction.RemoveFavourite -> stringResource(R.string.apppopup_tile_favourite)
    else -> stringResource(labelId())
}

@StringRes
private fun SheetAction.labelId(): Int = when (this) {
    SheetAction.Favourite -> R.string.apppopup_add_favourite
    SheetAction.RemoveFavourite -> R.string.apppopup_remove_favourite
    SheetAction.Folder -> R.string.apppopup_folder
    SheetAction.Edit -> R.string.apppopup_edit
    SheetAction.Hide -> R.string.apppopup_hide
    SheetAction.AddWidget -> R.string.apppopup_add_widget
    SheetAction.AppInfo -> R.string.apppopup_app_info
    SheetAction.Uninstall -> R.string.apppopup_uninstall
    SheetAction.Rename -> R.string.apppopup_rename
    SheetAction.OpenApp -> R.string.apppopup_open_app_sheet
    SheetAction.RemoveFromFavourites -> R.string.apppopup_remove_favourite
    SheetAction.EditMembers -> R.string.apppopup_edit_members
    SheetAction.DeleteFolder -> R.string.apppopup_delete_folder
}

private fun SheetAction.icon(): ImageVector = when (this) {
    SheetAction.Favourite -> Icons.Outlined.StarBorder
    SheetAction.RemoveFavourite -> Icons.Filled.Star
    SheetAction.Folder -> Icons.Filled.Folder
    SheetAction.Edit -> Icons.Filled.Edit
    SheetAction.Hide -> Icons.Filled.VisibilityOff
    SheetAction.AddWidget -> Icons.Filled.Widgets
    SheetAction.AppInfo -> Icons.Filled.Info
    SheetAction.Uninstall -> Icons.Filled.Delete
    SheetAction.Rename -> Icons.Filled.Edit
    SheetAction.OpenApp -> Icons.AutoMirrored.Filled.OpenInNew
    SheetAction.RemoveFromFavourites -> Icons.Filled.Star
    SheetAction.EditMembers -> Icons.Filled.Reorder
    SheetAction.DeleteFolder -> Icons.Filled.Delete
}
