package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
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
    val count = pluralStringResource(R.plurals.home_folder_app_count, folder.members.size, folder.members.size)
    DisposableEffect(key) { onDispose { bounds.remove(RowLayer.Favourites, key) } }

    DesignSystemAppRow(
        label = folder.name,
        onClick = { environment.onFolder(folder.id) },
        icon = { FolderIcons(folder.members) },
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha()
                translationX = environment.swipe.offsetOf(key)
                translationY = environment.drag.translationOf(key)
            }
            .zIndex(if (environment.drag.isDragged(key)) 1f else 0f)
            .onGloballyPositioned { bounds.update(RowLayer.Favourites, key, it.boundsInWindow()) }
            .then(
                if (environment.highlighted == RowRef(RowLayer.Favourites, key)) {
                    Modifier.background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
                } else {
                    Modifier
                },
            ),
        preview = { FolderCount(count) },
        customActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount),
        profileLabel = count,
        onClickLabel = stringResource(R.string.home_folder_action_open),
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = PaddingValues(vertical = HomeTokens.RowVerticalPadding),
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

/** The first four apps' icons in two rows of two, filling the icon's place. */
@Composable
private fun FolderIcons(members: List<AppEntry>) {
    Column(
        Modifier.size(Sizes.AppIconLarge),
        verticalArrangement = Arrangement.spacedBy(HomeTokens.FolderIconGap, Alignment.CenterVertically),
        horizontalAlignment = Alignment.Start,
    ) {
        members.take(MAX_SHOWN_ICONS).chunked(ICONS_PER_ROW).forEach { rowMembers ->
            Row(horizontalArrangement = Arrangement.spacedBy(HomeTokens.FolderIconGap)) {
                rowMembers.forEach { member ->
                    AppIcon(
                        id = member.id,
                        label = member.label,
                        shape = AppIconShape.System,
                        size = HomeTokens.FolderIconSize,
                    )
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
