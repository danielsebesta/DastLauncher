package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.core.ui.input.onSecondaryClick
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetOriginState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow as DesignSystemAppRow

/**
 * One pinned or listed shortcut as a home row, drawn by the same design-system row as an app: same height,
 * same label rules, same plate. What differs is only where a tap goes (the shortcut starts, with the row's
 * bounds as its source) and what a long-press opens (the Shortcut sheet; there is no Row popup for a
 * shortcut). The word "shortcut" is spoken, never drawn as a tag, so TalkBack reads "{label}, shortcut"
 * in one focus stop and the list stays a list of names.
 *
 * A disabled, missing or unavailable shortcut, or one in a paused profile, dims like a paused work app and
 * stays tappable: the tap explains instead of doing nothing. At 200% font the row grows with its label
 * (the design-system row has a minimum height, not a fixed one) and the icon keeps its size.
 */
@Composable
internal fun ShortcutRow(
    shortcut: HomeShortcut,
    layer: RowLayer,
    environment: RowEnvironment,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
    favouriteIndex: Int = -1,
    favouriteCount: Int = 0,
    origin: ShortcutSheetOriginState = ShortcutSheetOriginState.Home,
) {
    val id = shortcut.stableKey
    val bounds = environment.bounds
    val onClick = remember(bounds, layer, id, shortcut, environment) {
        { environment.onShortcutLaunch(shortcut, bounds.boundsOf(layer, id)?.toSourceBounds()) }
    }
    val onOptions = remember(shortcut, environment, origin) {
        { environment.onShortcutOptions(shortcut, origin) }
    }
    val showsLabel = layer != RowLayer.Favourites || environment.showFavouriteLabels
    val bleed = RowPlateBleed.of(environment.thumbSide, LocalLayoutDirection.current)
    val optionsLabel = stringResource(R.string.home_shortcut_action_options)
    val moveActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount)
    val customActions = remember(optionsLabel, onOptions, moveActions) {
        listOf(
            CustomAccessibilityAction(optionsLabel) {
                onOptions()
                true
            },
        ) + moveActions
    }
    val spokenState = when {
        shortcut.isProfilePaused -> stringResource(R.string.home_shortcut_paused_state)

        shortcut.profileKind == ProfileKind.Work || shortcut.profileKind == ProfileKind.Clone ->
            stringResource(R.string.home_shortcut_work_state)

        else -> stringResource(R.string.home_shortcut_state)
    }
    val pausedTag = stringResource(R.string.home_tag_paused)
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    DesignSystemAppRow(
        label = shortcut.label,
        onClick = onClick,
        onLongClick = onOptions,
        onLongClickLabel = optionsLabel,
        icon = { ShortcutIcon(shortcut, environment.loadShortcutIcon, environment.shortcutIconRevision) },
        modifier = modifier
            .rowPlateBleed(bleed)
            .graphicsLayer {
                this.alpha = alpha()
                translationX = environment.swipe.offsetOf(id)
                translationY = environment.drag.translationOf(id)
            }
            .zIndex(if (environment.drag.isDragged(id)) 1f else 0f)
            .onPlaced { bounds.update(layer, id, it) }
            .onContextMenuKey(onOptions)
            .onSecondaryClick(onOptions)
            .testTag("home-shortcut-row:$id"),
        preview = null,
        notificationCount = 0,
        profileLabel = spokenState,
        statusTags = if (shortcut.isProfilePaused) listOf(pausedTag) else emptyList(),
        dimmed = shortcut.isDimmed,
        customActions = customActions,
        onClickLabel = stringResource(R.string.home_app_action_open),
        showLabel = showsLabel,
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = environment.rowInUse(layer, id),
    )
}

/**
 * The shortcut's own icon on the row's plate, unbadged by the system and badged here for work and clone
 * profiles exactly as an app row is. No icon (gone, unavailable, or no loader wired) is the letter plate,
 * never a blank hole. A colour icon is a single layer, so it is legacy: it sits on the plate in the
 * chosen shape instead of being cut by it. A themed glyph is tinted on the themed plate, as an app
 * row's glyph is. [revision] changes when the themed style changes, so the icon is asked for again
 * instead of keeping the picture the row first loaded.
 */
@Composable
internal fun ShortcutIcon(
    shortcut: HomeShortcut,
    load: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    revision: Int = 0,
) {
    val density = LocalDensity.current
    val sizePx = with(density) { Sizes.HomeRowIcon.roundToPx() }
    val icon by produceState<ShortcutRowIcon?>(null, shortcut.key, load, sizePx, revision) {
        value = load?.invoke(shortcut, sizePx)
    }
    val badge: (@Composable () -> Unit)? =
        if (shortcut.profileKind == ProfileKind.Work || shortcut.profileKind == ProfileKind.Clone) {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        } else {
            null
        }
    val shown = icon
    if (shown == null) {
        AppIcon(
            label = shortcut.label,
            size = Sizes.HomeRowIcon,
            badge = badge,
            desaturated = shortcut.isDimmed,
            showLetter = true,
        )
    } else {
        AppIcon(
            label = shortcut.label,
            size = Sizes.HomeRowIcon,
            badge = badge,
            desaturated = shortcut.isDimmed,
            legacy = !shown.themed,
            themed = shown.themed,
            icon = {
                Image(
                    bitmap = shown.bitmap.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                )
            },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun ShortcutRowPreview() {
    DastLauncherTheme {
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        ShortcutRow(
            shortcut = PreviewData.previewShortcut,
            layer = RowLayer.AppList,
            environment = previewEnvironment(scope, ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun ShortcutRowLargeFontPreview() {
    DastLauncherTheme {
        val scope = androidx.compose.runtime.rememberCoroutineScope()
        ShortcutRow(
            shortcut = PreviewData.previewShortcut.copy(label = "A very long progressive web app name"),
            layer = RowLayer.Favourites,
            environment = previewEnvironment(scope, ThumbSide.Left),
            alpha = { 1f },
        )
    }
}
