package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction

/**
 * Favourite, Folder, Edit and Hide as one connected group. A favourited entry selects the Favourite tile
 * (`primaryContainer` and a filled star). The other tiles are actions, not a second choice: [selected] is a
 * sentinel outside the list when the entry is not a favourite, so none of them draw as selected.
 *
 * TalkBack custom actions keep the full verb ("Add to favourites", "Remove from favourites") while the tile
 * itself stays the one-line label.
 */
@Composable
internal fun AppSheetActionGroup(
    actions: List<SheetAction>,
    favouriteSelected: Boolean,
    onAction: (SheetAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (actions.isEmpty()) return
    val spoken = actions.map { action -> action to action.asItem().label }
    ConnectedButtonGroup(
        options = actions,
        selected = if (favouriteSelected) SheetAction.RemoveFavourite else SheetAction.AppInfo,
        onSelect = onAction,
        label = { it.tileLabel() },
        modifier = modifier.semantics {
            customActions = spoken.map { (action, label) ->
                CustomAccessibilityAction(label) {
                    onAction(action)
                    true
                }
            }
        },
        icon = { action, selected ->
            if (action == SheetAction.Favourite || action == SheetAction.RemoveFavourite) {
                Icon(
                    imageVector = if (selected) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = null,
                )
            }
        },
    )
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
