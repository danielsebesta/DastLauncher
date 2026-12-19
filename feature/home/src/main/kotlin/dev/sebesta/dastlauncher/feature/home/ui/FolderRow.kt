package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow as DesignSystemAppRow

/**
 * A folder among the favourites, drawn like an app row by the design system's [DesignSystemAppRow]: the first
 * apps' icons in a small grid in the icon's place, the name and how many apps it holds. No card, no border
 * (home design brief 1). A tap, a long-press or a swipe toward the thumb opens its Folder sheet, which is where
 * its apps are (folders spec rule 2). Like [AppRow], this adapter only wires the swipe offset, the scrub alpha
 * and highlight, and the row's window bounds.
 */
@Composable
internal fun FolderRow(
    folder: HomeFavourite.Folder,
    environment: RowEnvironment,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
    favouriteIndex: Int = -1,
    favouriteCount: Int = 0,
) {
    val key = folderRowId(folder.id)
    val bounds = environment.bounds
    val count = pluralStringResource(R.plurals.home_folder_item_count, folder.members.size, folder.members.size)
    val bleed = RowPlateBleed.of(environment.thumbSide, LocalLayoutDirection.current)
    val onClick = remember(environment, folder.id) { { environment.onFolder(folder.id) } }
    // Per row through derived state, as in AppRow: only this folder's own flip recomposes it.
    val inUse by remember(environment, key) {
        derivedStateOf { environment.rowInUse(RowLayer.Favourites, key) }
    }
    val dragged by remember(environment, key) {
        derivedStateOf { environment.drag.isDragged(key) }
    }
    val customActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount)
    DisposableEffect(key) { onDispose { bounds.remove(RowLayer.Favourites, key) } }

    DesignSystemAppRow(
        label = folder.name,
        onClick = onClick,
        icon = { FolderIcons(folder.members) },
        modifier = modifier
            .rowPlateBleed(bleed)
            .graphicsLayer {
                this.alpha = alpha()
                translationX = environment.swipe.offsetOf(key)
                translationY = environment.drag.translationOf(key)
            }
            .zIndex(if (dragged) 1f else 0f)
            .onPlaced { bounds.update(RowLayer.Favourites, key, it) }
            .testTag(HomeTestTags.folderRow(folder.id)),
        preview = { FolderCount(count) },
        customActions = customActions,
        profileLabel = count,
        onClickLabel = stringResource(R.string.home_folder_action_open),
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = inUse,
    )
}

/** How many apps the folder holds, under its name; the row's state description speaks the same count. */
@Composable
private fun FolderCount(count: String) {
    Text(
        text = count,
        style = MaterialTheme.typography.bodyMedium,
        color = DastTheme.onWallpaperColors.onWallpaperVariant,
    )
}

/**
 * The first four apps' icons in two rows of two on a tonal plate in the user's icon shape, the size of an app icon,
 * so the folder carries the same visual weight as the app rows around it (night lane, bug 2). The grid is centred on
 * the plate and filled from the start.
 */
@Composable
private fun FolderIcons(members: List<HomeFolderMember>) {
    val shownRows = remember(members) { members.take(MAX_SHOWN_ICONS).chunked(ICONS_PER_ROW) }
    AppIconContainer(size = Sizes.HomeRowIcon, plate = true) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val iconSize = if (members.size == 1) maxWidth else (maxWidth - HomeTokens.FolderIconGap) / ICONS_PER_ROW
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(
                    HomeTokens.FolderIconGap,
                    Alignment.CenterVertically,
                ),
            ) {
                shownRows.forEach { rowMembers ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            HomeTokens.FolderIconGap,
                            Alignment.CenterHorizontally,
                        ),
                    ) {
                        rowMembers.forEach { member ->
                            when (member) {
                                is HomeFolderMember.App -> AppIcon(
                                    id = member.entry.id,
                                    label = member.entry.label,
                                    shape = AppIconShape.System,
                                    size = iconSize,
                                )

                                is HomeFolderMember.Shortcut -> dev.sebesta.dastlauncher.core.ui.AppIcon(
                                    label = member.shortcut.label,
                                    shape = AppIconShape.System,
                                    size = iconSize,
                                    showLetter = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private const val MAX_SHOWN_ICONS = 4
private const val ICONS_PER_ROW = 2

private val PreviewFolder = PreviewData.favouriteItemsWithFolder.filterIsInstance<HomeFavourite.Folder>().first()

@Preview(widthDp = 360)
@Composable
private fun FolderRowPreview() {
    DastLauncherTheme {
        FolderRow(
            folder = PreviewFolder,
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun FolderRowLeftThumbPreview() {
    DastLauncherTheme {
        FolderRow(
            folder = PreviewFolder,
            environment = previewEnvironment(rememberCoroutineScope(), ThumbSide.Left),
            alpha = { 1f },
        )
    }
}
