package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Reorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonKind
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction

@Composable
internal fun AppSheetActionGroup(
    actions: List<SheetAction>,
    favouriteSelected: Boolean,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
    appName: String = "",
) {
    if (actions.isEmpty()) return
    val spoken = actions.map { action -> action to action.asItem(appName).label }
    ExpressiveMotion {
        ConnectedButtonGroup(
            options = actions,
            selected = if (favouriteSelected) SheetAction.RemoveFavourite else SheetAction.AppInfo,
            onSelect = onAction,
            kind = { action -> action.tileKind() },
            label = { it.tileLabel(appName) },
            modifier = modifier.semantics {
                customActions = spoken.map { (action, label) ->
                    CustomAccessibilityAction(label) {
                        onAction(action)
                        true
                    }
                }
            },
            icon = { action, selected ->
                action.tileIcon(selected)?.let { Icon(imageVector = it, contentDescription = null) }
            },
        )
    }
}

private fun SheetAction.tileKind(): ConnectedButtonKind =
    if (isFavouriteToggle()) ConnectedButtonKind.Toggle else ConnectedButtonKind.Action

private fun SheetAction.isFavouriteToggle(): Boolean =
    this == SheetAction.Favourite || this == SheetAction.RemoveFavourite

private fun SheetAction.tileIcon(selected: Boolean): ImageVector? = when (this) {
    SheetAction.Favourite, SheetAction.RemoveFavourite ->
        if (selected) Icons.Filled.Star else Icons.Outlined.StarBorder

    SheetAction.Folder, SheetAction.RemoveFromFolder -> Icons.Outlined.Folder

    SheetAction.ReorderFavourites -> Icons.Filled.Reorder

    SheetAction.Edit -> Icons.Outlined.Edit

    SheetAction.OpenApp -> Icons.AutoMirrored.Filled.OpenInNew

    SheetAction.RemoveFromList -> Icons.Filled.Delete

    SheetAction.Hide -> Icons.Outlined.VisibilityOff

    else -> null
}

@Preview(widthDp = 360)
@Composable
private fun AppSheetActionGroupPreview() {
    DastLauncherTheme {
        AppSheetActionGroup(
            actions = listOf(
                SheetAction.RemoveFavourite,
                SheetAction.Folder,
                SheetAction.Edit,
                SheetAction.Hide,
            ),
            favouriteSelected = true,
            onAction = {},
        )
    }
}
