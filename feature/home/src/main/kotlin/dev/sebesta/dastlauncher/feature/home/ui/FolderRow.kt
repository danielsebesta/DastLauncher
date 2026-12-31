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
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.FolderNotifications
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.ofFolder
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow as DesignSystemAppRow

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
    val reorderable = environment.reorders(RowLayer.Favourites, favouriteIndex)
    val count = pluralStringResource(R.plurals.home_folder_item_count, folder.members.size, folder.members.size)
    val bleed = RowPlateBleed.of(environment.thumbSide, LocalLayoutDirection.current)
    val onClick = remember(environment, folder.id) {
        { environment.onFolder(folder.id) }
    }
    val inUse by remember(environment, key) {
        derivedStateOf { environment.rowInUse(RowLayer.Favourites, key) }
    }
    val dragged by remember(environment, key) {
        derivedStateOf { environment.drag.isDragged(key) }
    }
    val notifications by remember(environment, folder.members) {
        derivedStateOf { environment.notifications.value.ofFolder(folder.members) }
    }
    val customActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount)
    DisposableEffect(key) { onDispose { bounds.remove(RowLayer.Favourites, key) } }

    DesignSystemAppRow(
        label = folder.name,
        onClick = onClick,
        icon = { FolderIcons(folder.members, environment.landsInIcons, environment.loadShortcutIcon) },
        modifier = modifier
            .reorderRow(reorderable, key, environment)
            .rowPlateBleed(bleed)
            .rowMotion(environment, key, alpha)
            .zIndex(if (dragged) 1f else 0f)
            .onPlaced { bounds.update(RowLayer.Favourites, key, it) }
            .testTag(HomeTestTags.folderRow(folder.id))
            .reorderPlate(reorderable, lifted = environment.drag.isDragged(key)),
        preview = { FolderDetail(count, notifications) },
        trailing = reorderHandle(reorderable, key),
        notificationCount = notifications?.count ?: 0,
        notificationCountExceedsCap = notifications?.exceedsCap ?: false,
        customActions = customActions,
        profileLabel = count,
        onClickLabel = stringResource(R.string.home_folder_action_open),
        minHeight = reorderMinHeight(reorderable),
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = inUse || reorderable,
    )
}

@Composable
private fun FolderDetail(count: String, notifications: FolderNotifications?) {
    val preview = notifications?.preview ?: return FolderCount(count)
    val title = if (preview.title.isBlank()) {
        notifications.appLabel
    } else {
        stringResource(R.string.home_folder_preview_title, notifications.appLabel, preview.title)
    }
    AppRowPreview(preview.copy(title = title))
}

@Composable
private fun FolderCount(count: String) {
    Text(
        text = count,
        style = MaterialTheme.typography.bodyMedium,
        color = DastTheme.onWallpaperColors.onWallpaperVariant,
    )
}

@Composable
private fun FolderIcons(
    members: List<HomeFolderMember>,
    landsInIcons: Boolean,
    loadShortcutIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
) {
    val shownRows = remember(members) { members.take(MAX_SHOWN_ICONS).chunked(ICONS_PER_ROW) }
    AppIconContainer(size = DastTheme.listDensity.iconSize, plate = true) {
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
                                    modifier = if (landsInIcons) {
                                        Modifier.launchIcon(
                                            member.entry.id,
                                            IconPlace.Home,
                                            isPrivate = member.entry.profileKind == ProfileKind.Private,
                                        )
                                    } else {
                                        Modifier
                                    },
                                    shape = AppIconShape.System,
                                    size = iconSize,
                                )

                                is HomeFolderMember.Shortcut -> ShortcutIcon(
                                    shortcut = member.shortcut,
                                    load = loadShortcutIcon,
                                    place = IconPlace.Home.takeIf { landsInIcons },
                                    size = iconSize,
                                    shape = AppIconShape.System,
                                    corner = ShortcutIconCorner.Empty,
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
