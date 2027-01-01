package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.logic.actions
import dev.sebesta.dastlauncher.feature.apppopup.logic.folderActions

@Composable
internal fun folderActionItems(canAddWidget: Boolean): List<ActionItem> =
    actionItems(folderActions(canAddWidget))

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

@Composable
internal fun SheetAction.tileLabel(appName: String = ""): String = when (this) {
    SheetAction.Favourite, SheetAction.RemoveFavourite -> stringResource(R.string.apppopup_tile_favourite)
    SheetAction.ChangeIcon -> stringResource(R.string.apppopup_tile_icon)
    SheetAction.OpenApp -> stringResource(R.string.apppopup_open_app_menu)
    else -> stringResource(labelId())
}

@StringRes
private fun SheetAction.labelId(): Int = actionLabels.getValue(this)

private val actionLabels = mapOf(
    SheetAction.Favourite to R.string.apppopup_add_favourite,
    SheetAction.RemoveFavourite to R.string.apppopup_remove_favourite,
    SheetAction.Folder to R.string.apppopup_folder,
    SheetAction.ReorderFavourites to R.string.apppopup_reorder_favourites,
    SheetAction.Edit to R.string.apppopup_edit,
    SheetAction.ChangeIcon to R.string.apppopup_change_icon,
    SheetAction.Hide to R.string.apppopup_hide,
    SheetAction.AddWidget to R.string.apppopup_add_widget,
    SheetAction.ScreenTime to R.string.apppopup_screen_time,
    SheetAction.AppInfo to R.string.apppopup_app_info,
    SheetAction.Uninstall to R.string.apppopup_uninstall,
    SheetAction.Rename to R.string.apppopup_rename,
    SheetAction.OpenApp to R.string.apppopup_open_app_sheet,
    SheetAction.RemoveFromFolder to R.string.apppopup_remove_from_folder,
    SheetAction.RemoveFromList to R.string.apppopup_remove_from_list,
    SheetAction.EditMembers to R.string.apppopup_edit_members,
    SheetAction.DeleteFolder to R.string.apppopup_delete_folder,
)

private fun SheetAction.icon(): ImageVector = actionIcons.getValue(this)

private val actionIcons = mapOf(
    SheetAction.Favourite to Icons.Outlined.StarBorder,
    SheetAction.RemoveFavourite to Icons.Filled.Star,
    SheetAction.Folder to Icons.Filled.Folder,
    SheetAction.ReorderFavourites to Icons.Outlined.SwapVert,
    SheetAction.Edit to Icons.Filled.Edit,
    SheetAction.ChangeIcon to Icons.Filled.Palette,
    SheetAction.Hide to Icons.Filled.VisibilityOff,
    SheetAction.AddWidget to Icons.Filled.Widgets,
    SheetAction.ScreenTime to Icons.Filled.Timer,
    SheetAction.AppInfo to Icons.Filled.Info,
    SheetAction.Uninstall to Icons.Filled.Delete,
    SheetAction.Rename to Icons.Filled.Edit,
    SheetAction.OpenApp to Icons.AutoMirrored.Filled.OpenInNew,
    SheetAction.RemoveFromFolder to Icons.Filled.Folder,
    SheetAction.RemoveFromList to Icons.Filled.Delete,
    SheetAction.EditMembers to Icons.Filled.Reorder,
    SheetAction.DeleteFolder to Icons.Filled.Delete,
)
