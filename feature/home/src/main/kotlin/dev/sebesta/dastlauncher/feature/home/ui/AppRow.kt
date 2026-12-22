package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.core.ui.input.onSecondaryClick
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import kotlinx.coroutines.CoroutineScope
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow as DesignSystemAppRow

@Composable
internal fun AppRow(
    app: AppEntry,
    layer: RowLayer,
    environment: RowEnvironment,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
    favouriteIndex: Int = -1,
    favouriteCount: Int = 0,
    isSuggestion: Boolean = false,
    idPrefix: String = "",
) {
    val id = idPrefix + rowId(app.id)
    val bounds = environment.bounds
    val openNotificationLabel = stringResource(R.string.home_app_action_open_notification)
    val openRowPopup = rememberRowPopup(app, layer, id, environment)
    val openPreview = remember(bounds, layer, id, app, environment) {
        { key: String ->
            environment.onPreviewOpen(app, key, bounds.boundsOf(layer, id)?.toSourceBounds())
        }
    }
    val onClick = remember(bounds, layer, id, app, environment) {
        { environment.onLaunch(app, bounds.boundsOf(layer, id)?.toSourceBounds()) }
    }
    val states = rememberAppRowStates(app)
    val notifications by remember(environment, app.id) {
        derivedStateOf { environment.notifications.value.of(app.id) }
    }
    val inUse by remember(environment, layer, id) {
        derivedStateOf { environment.rowInUse(layer, id) }
    }
    val preview = notifications?.preview
    val showsLabel = layer != RowLayer.Favourites || environment.showFavouriteLabels
    val bleed = RowPlateBleed.of(environment.thumbSide, LocalLayoutDirection.current)
    val customActions = rememberAppRowCustomActions(
        app = app,
        environment = environment,
        favouriteIndex = favouriteIndex,
        favouriteCount = favouriteCount,
        preview = preview,
        isSuggestion = isSuggestion,
        openNotificationLabel = openNotificationLabel,
        openRowPopup = openRowPopup,
        openPreview = openPreview,
    )
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    DesignSystemAppRow(
        label = app.label,
        onClick = onClick,
        icon = { RowIcon(app, states) },
        modifier = modifier
            .rowPlateBleed(bleed)
            .rowChrome(environment, layer, id, alpha, openRowPopup)
            .testTag(HomeTestTags.appRow(id)),
        preview = preview?.let { shown -> { NotificationPreviewLine(text = shown.text, unread = true) } },
        trailing = openRowPopup.takeIf { preview != null && showsLabel }?.let { { NotificationDetailButton(it) } },
        notificationCount = notifications?.count ?: 0,
        profileLabel = states.profileLabel,
        statusTags = states.tags,
        spokenStates = states.spokenStates,
        suspended = states.suspended,
        customActions = customActions,
        onClickLabel = stringResource(R.string.home_app_action_open),
        showLabel = showsLabel,
        notificationCountExceedsCap = notifications?.exceedsCap ?: false,
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = inUse,
    )
}

@Composable
@Suppress("LongParameterList")
private fun rememberAppRowCustomActions(
    app: AppEntry,
    environment: RowEnvironment,
    favouriteIndex: Int,
    favouriteCount: Int,
    preview: RowNotificationPreview?,
    isSuggestion: Boolean,
    openNotificationLabel: String,
    openRowPopup: () -> Unit,
    openPreview: (String) -> Unit,
): List<CustomAccessibilityAction> {
    val dismissPreviewLabel = stringResource(R.string.home_app_action_dismiss_preview)
    val dismissSuggestionLabel = stringResource(R.string.home_suggestion_dismiss)
    val optionsActionLabel = stringResource(R.string.home_app_action_options)
    val rowPopupActionLabel = stringResource(R.string.home_app_action_row_popup)
    val moveActions = favouriteMoveActions(environment, favouriteIndex, favouriteCount)
    return remember(
        app,
        environment,
        optionsActionLabel,
        rowPopupActionLabel,
        openRowPopup,
        moveActions,
        preview,
        openNotificationLabel,
        dismissPreviewLabel,
        openPreview,
        isSuggestion,
        dismissSuggestionLabel,
    ) {
        buildList {
            add(
                CustomAccessibilityAction(optionsActionLabel) {
                    environment.onOptions(app)
                    true
                },
            )
            add(
                CustomAccessibilityAction(rowPopupActionLabel) {
                    openRowPopup()
                    true
                },
            )
            addAll(moveActions)
            addAll(
                previewActions(
                    preview,
                    openNotificationLabel,
                    dismissPreviewLabel,
                    openPreview,
                    environment.onPreviewDismiss,
                ),
            )
            addAll(
                suggestionActions(isSuggestion, dismissSuggestionLabel) {
                    environment.onDismissSuggestion(app)
                },
            )
        }
    }
}

@Composable
private fun NotificationDetailButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.home_app_action_row_popup),
            tint = DastTheme.onWallpaperColors.onWallpaper,
        )
    }
}

@Composable
private fun Modifier.rowChrome(
    environment: RowEnvironment,
    layer: RowLayer,
    id: String,
    alpha: () -> Float,
    openRowPopup: () -> Unit,
): Modifier {
    val dragged by remember(environment, id) {
        derivedStateOf { environment.drag.isDragged(id) }
    }
    return graphicsLayer {
        compositingStrategy = CompositingStrategy.ModulateAlpha
        this.alpha = alpha()
        translationX = environment.swipe.offsetOf(id)
        translationY = environment.drag.translationOf(id)
    }
        .zIndex(if (dragged) 1f else 0f)
        .onPlaced { environment.bounds.update(layer, id, it) }
        .onContextMenuKey(openRowPopup)
        .onSecondaryClick(openRowPopup)
}

@Composable
private fun RowIcon(app: AppEntry, states: AppRowStates) {
    AppIcon(
        id = app.id,
        label = app.label,
        modifier = if (states.dimmed) Modifier.graphicsLayer { alpha = DIMMED_ICON_ALPHA } else Modifier,
        size = Sizes.HomeRowIcon,
        desaturated = states.suspended,
        badge = when {
            states.showsWorkBadge -> {
                { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
            }

            states.privateBadge != null -> {
                { ProfileBadge(painter = rememberVectorPainter(Icons.Outlined.Lock)) }
            }

            else -> null
        },
    )
}

private const val DIMMED_ICON_ALPHA = 0.38f

private val PreviewApp = PreviewData.entry("Messages", "M")

@Preview(widthDp = 360)
@Composable
private fun AppRowPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = PreviewApp,
            layer = RowLayer.Favourites,
            environment = previewEnvironment(scope, ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowWithIconPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current)) {
            AppRow(
                app = PreviewApp,
                layer = RowLayer.Favourites,
                environment = previewEnvironment(scope, ThumbSide.Right),
                alpha = { 1f },
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowLeftThumbPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = PreviewApp,
            layer = RowLayer.Favourites,
            environment = previewEnvironment(scope, ThumbSide.Left),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowPausedWorkPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = PreviewApp.copy(profileKind = ProfileKind.Work, isProfilePaused = true),
            layer = RowLayer.AppList,
            environment = previewEnvironment(scope, ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowSuspendedPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = PreviewApp.copy(isSuspended = true),
            layer = RowLayer.AppList,
            environment = previewEnvironment(scope, ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

internal fun previewEnvironment(scope: CoroutineScope, thumbSide: ThumbSide) = RowEnvironment(
    thumbSide = thumbSide,
    bounds = RowBoundsRegistry(),
    swipe = RowSwipeState(scope),
    highlighted = mutableStateOf(null),
    notifications = mutableStateOf(RowNotifications.None),
    onLaunch = { _, _ -> },
    onPreviewOpen = { _, _, _ -> },
    onPreviewDismiss = {},
    onOptions = {},
    onFolder = {},
    onRowPopup = { _, _ -> },
)
