package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.systembars.sheetPropertiesOverScreen
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.PreviewData

/**
 * The Edit favourites mode: the favourites block as one list with an up and a down button on every row, so the
 * order changes without a long-press drag. Each tap writes at once; Done or Back leaves the mode.
 *
 * @param onMove moves the favourite at the first index to the second, as [HomeFavourite] positions in the block.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditFavouritesSheet(
    favourites: List<HomeFavourite>,
    onMove: (from: Int, to: Int) -> Unit,
    onDismiss: () -> Unit,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    /** The active mode's name while one shows its own list; the sheet edits the underlying rows. */
    activeModeName: String? = null,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    ModalBottomSheet(
        properties = sheetPropertiesOverScreen(),
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = BottomSheetDefaults.ExpandedShape,
    ) {
        EditFavouritesContent(
            favourites,
            onMove,
            onDismiss,
            loadShortcutRowIcon = loadShortcutRowIcon,
            activeModeName = activeModeName,
        )
    }
}

/** Sheet body without the modal wrapper, for previews and goldens. */
@Composable
internal fun EditFavouritesContent(
    favourites: List<HomeFavourite>,
    onMove: (from: Int, to: Int) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    /** The active mode's name while one shows its own list; the sheet edits the underlying rows. */
    activeModeName: String? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.home_menu_edit_favourites),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
        )
        // While a mode is active this sheet edits the user's own favourites,
        // not the list home is showing; without the note the edits look lost.
        // The note wraps at 200% font and is read as plain text after the heading.
        if (activeModeName != null) {
            Text(
                text = stringResource(R.string.home_mode_editing_note, activeModeName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            favourites.forEachIndexed { index, favourite ->
                EditFavouriteRow(
                    favourite = favourite,
                    loadShortcutRowIcon = loadShortcutRowIcon,
                    canMoveUp = index > 0,
                    canMoveDown = index < favourites.lastIndex,
                    onMoveUp = { onMove(index, index - 1) },
                    onMoveDown = { onMove(index, index + 1) },
                )
            }
        }
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.home_edit_favourites_done))
        }
    }
}

@Composable
private fun EditFavouriteRow(
    favourite: HomeFavourite,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        when (favourite) {
            is HomeFavourite.App -> AppIcon(
                id = favourite.entry.id,
                label = favourite.entry.label,
                size = Sizes.HomeRowIcon,
            )

            is HomeFavourite.Shortcut -> ShortcutIcon(favourite.shortcut, loadShortcutRowIcon)

            is HomeFavourite.Folder -> Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                modifier = Modifier.padding(Spacing.Small),
            )
        }
        Text(
            text = when (favourite) {
                is HomeFavourite.App -> favourite.entry.label
                is HomeFavourite.Shortcut -> favourite.shortcut.label
                is HomeFavourite.Folder -> favourite.name
            },
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
        )
        FilledTonalIconButton(onClick = onMoveUp, enabled = canMoveUp) {
            Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = stringResource(R.string.home_app_action_move_up))
        }
        FilledTonalIconButton(onClick = onMoveDown, enabled = canMoveDown) {
            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = stringResource(R.string.home_app_action_move_down),
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun EditFavouritesContentPreview() {
    DastLauncherTheme {
        EditFavouritesContent(
            favourites = listOf(
                HomeFavourite.App(PreviewData.entry("Phone", "P")),
                HomeFavourite.Folder(1L, "Social", listOf(HomeFolderMember.App(PreviewData.entry("Messages", "M")))),
                HomeFavourite.App(PreviewData.entry("Camera", "C")),
            ),
            onMove = { _, _ -> },
            onDone = {},
        )
    }
}
