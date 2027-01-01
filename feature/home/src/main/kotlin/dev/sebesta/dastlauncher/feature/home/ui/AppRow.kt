package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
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
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.core.ui.input.onSecondaryClick
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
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
    val focusReturn = rememberPopupFocusReturn(environment.popupOpen)
    val openRowPopup = rememberRowPopup(app, layer, id, environment, focusReturn)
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
    val inUse by remember(environment, layer, id) { derivedStateOf { environment.rowInUse(layer, id) } }
    val reorderable = environment.reorders(layer, favouriteIndex)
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
        openNotificationLabel = stringResource(R.string.home_app_action_open_notification),
        openRowPopup = openRowPopup,
        openPreview = openPreview,
    )
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    DesignSystemAppRow(
        label = app.label,
        onClick = onClick,
        icon = { RowIcon(app, states, layer.iconPlace.takeIf { environment.landsInIcons }) },
        modifier = modifier
            .reorderRow(reorderable, id, environment)
            .rowPlateBleed(bleed)
            .rowChrome(environment, layer, id, alpha, openRowPopup, focusReturn) { environment.onOptions(app) }
            .testTag(HomeTestTags.appRow(id))
            .reorderPlate(reorderable, lifted = environment.drag.isDragged(id)),
        preview = preview?.let { shown -> { AppRowPreview(shown) } },
        trailing = rowTrailing(reorderable, id, openRowPopup.takeIf { preview != null }) {
            environment.onRemoveFavourite(app)
        },
        notificationCount = notifications?.count ?: 0,
        profileLabel = states.profileLabel,
        statusTags = states.tags,
        spokenStates = states.spokenStates,
        suspended = states.suspended,
        customActions = customActions,
        onClickLabel = stringResource(R.string.home_app_action_open),
        showLabel = showsLabel,
        notificationCountExceedsCap = notifications?.exceedsCap ?: false,
        minHeight = reorderMinHeight(reorderable),
        contentPadding = bleed.contentPadding(vertical = HomeTokens.RowVerticalPadding),
        active = inUse || reorderable,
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
            if (environment.reorderMode) {
                addAll(moveActions)
                return@buildList
            }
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
private fun Modifier.rowChrome(
    environment: RowEnvironment,
    layer: RowLayer,
    id: String,
    alpha: () -> Float,
    openRowPopup: () -> Unit,
    focusReturn: PopupFocusReturn,
    onOptions: () -> Unit,
): Modifier {
    val dragged by remember(environment, id) {
        derivedStateOf { environment.drag.isDragged(id) }
    }
    val graphics = rowMotion(environment, id, alpha)
        .zIndex(if (dragged) 1f else 0f)
        .onPlaced { environment.bounds.update(layer, id, it) }
    return if (environment.reorderMode) {
        graphics
    } else {
        graphics
            .focusRequester(focusReturn.row)
            .onContextMenuKey(openRowPopup)
            .onSecondaryClick(openRowPopup)
            .longPressAction(stringResource(R.string.home_app_action_options), onOptions)
    }
}

@Composable
private fun RowIcon(app: AppEntry, states: AppRowStates, place: IconPlace?) {
    val placed = if (place == null) {
        Modifier
    } else {
        Modifier.launchIcon(app.id, place, isPrivate = app.profileKind == ProfileKind.Private)
    }
    AppIcon(
        id = app.id,
        label = app.label,
        modifier = placed
            .then(if (states.dimmed) Modifier.graphicsLayer { alpha = DIMMED_ICON_ALPHA } else Modifier),
        size = DastTheme.listDensity.iconSize,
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
private fun AppRowPlainPreview() {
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
