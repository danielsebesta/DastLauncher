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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.core.ui.input.onSecondaryClick
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetOriginState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow as DesignSystemAppRow
import dev.sebesta.dastlauncher.data.icons.AppIcon as LoadedAppIcon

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
    val reorderable = environment.reorders(layer, favouriteIndex)
    val onClick = remember(bounds, layer, id, shortcut, environment) {
        {
            environment.onShortcutLaunch(shortcut, bounds.boundsOf(layer, id)?.toSourceBounds())
        }
    }
    val onOptions = remember(shortcut, environment, origin) {
        { environment.onShortcutOptions(shortcut, origin) }
    }
    val showsLabel = layer != RowLayer.Favourites || environment.showFavouriteLabels
    val bleed = RowPlateBleed.of(environment.thumbSide, LocalLayoutDirection.current)
    val optionsLabel = stringResource(R.string.home_shortcut_action_options)
    val moveActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount)
    val customActions = rememberShortcutActions(optionsLabel, onOptions, moveActions, environment.reorderMode)
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    DesignSystemAppRow(
        label = shortcut.label,
        onClick = onClick,
        icon = {
            val place = layer.iconPlace.takeIf { environment.landsInIcons }
            ShortcutIcon(shortcut, environment.loadShortcutIcon, place)
        },
        modifier = modifier
            .reorderRow(reorderable, id, environment)
            .rowPlateBleed(bleed)
            .rowMotion(environment, id, alpha)
            .zIndex(if (environment.drag.isDragged(id)) 1f else 0f)
            .onPlaced { bounds.update(layer, id, it) }
            .rowMenuKeys(enabled = !environment.reorderMode, label = optionsLabel, onMenu = onOptions)
            .testTag("home-shortcut-row:$id")
            .reorderPlate(reorderable, lifted = environment.drag.isDragged(id)),
        preview = null,
        trailing = reorderHandle(reorderable, id),
        notificationCount = 0,
        profileLabel = shortcut.spokenState(),
        dimmed = shortcut.isDimmed,
        customActions = customActions,
        onClickLabel = stringResource(R.string.home_app_action_open),
        showLabel = showsLabel,
        minHeight = reorderMinHeight(reorderable),
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = environment.rowInUse(layer, id) || reorderable,
    )
}

@Composable
private fun HomeShortcut.spokenState(): String = when {
    isProfilePaused -> stringResource(R.string.home_shortcut_paused_state)

    profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone ->
        stringResource(R.string.home_shortcut_work_state)

    else -> stringResource(R.string.home_shortcut_state)
}

@Composable
private fun rememberShortcutActions(
    optionsLabel: String,
    onOptions: () -> Unit,
    moveActions: List<CustomAccessibilityAction>,
    reorderMode: Boolean,
): List<CustomAccessibilityAction> = remember(optionsLabel, onOptions, moveActions, reorderMode) {
    val options = CustomAccessibilityAction(optionsLabel) {
        onOptions()
        true
    }
    if (reorderMode) moveActions else listOf(options) + moveActions
}

@Composable
private fun Modifier.rowMenuKeys(enabled: Boolean, label: String, onMenu: () -> Unit): Modifier =
    if (enabled) {
        onContextMenuKey(onMenu).onSecondaryClick(onMenu).longPressAction(label, onMenu)
    } else {
        this
    }

@Composable
internal fun ShortcutIcon(
    shortcut: HomeShortcut,
    load: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    place: IconPlace?,
    size: Dp = DastTheme.listDensity.iconSize,
) {
    val badge: (@Composable () -> Unit)? =
        if (shortcut.profileKind == ProfileKind.Work || shortcut.profileKind == ProfileKind.Clone) {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        } else {
            null
        }
    val placed = if (place == null) Modifier else Modifier.launchIcon(shortcut.stableKey, place)
    val customIconId = shortcut.customIconEntryId
    if (customIconId != null) {
        LoadedAppIcon(
            id = customIconId,
            label = shortcut.label,
            modifier = placed,
            size = size,
            badge = badge,
            desaturated = shortcut.isDimmed,
        )
        return
    }
    val density = LocalDensity.current
    val sizePx = with(density) { size.roundToPx() }
    val icon by produceState<ShortcutRowIcon?>(null, shortcut.key, load, sizePx) {
        value = load?.invoke(shortcut, sizePx)
    }
    val shown = icon
    if (shown == null) {
        AppIcon(
            label = shortcut.label,
            modifier = placed,
            size = size,
            badge = badge,
            desaturated = shortcut.isDimmed,
            showLetter = true,
        )
    } else {
        AppIcon(
            label = shortcut.label,
            modifier = placed,
            size = size,
            badge = badge,
            desaturated = shortcut.isDimmed,
            legacy = shown.needsPlate,
            themed = shown.themed,
            maskable = shown.maskable,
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
