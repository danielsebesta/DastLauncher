package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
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

/**
 * One app, as a favourite or in the list, drawn by the design system's [DesignSystemAppRow]: the icon at the
 * left, the label right of it. This adapter only wires what the column adds around the row: its window bounds
 * for the touch arbiter, the swipe offset and scrub alpha, the scrubbed row's highlight, and the keyboard
 * shortcut to the row popup. The surface is laid out left to right (see HomeContent), so the design system's
 * start edge is the physical left edge here, whichever the thumb side is (home and rail spec rule 6). The preview
 * under a favourite opens that notification instead of the app (notifications spec rule 17).
 *
 * @param idPrefix prefixes the row's bounds and swipe id, so a section that can list the same app as another row
 *   (the "DastLauncher" section at the end of the list) keeps its own row identity in the arbiter.
 */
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
    val dismissPreviewLabel = stringResource(R.string.home_app_action_dismiss_preview)
    val dismissSuggestionLabel = stringResource(R.string.home_suggestion_dismiss)
    val openRowPopup: () -> Unit = {
        bounds.boundsOf(layer, id)?.let { environment.onRowPopup(app, it.toSourceBounds()) }
    }
    val openPreview: (String) -> Unit = { key ->
        environment.onPreviewOpen(app, key, bounds.boundsOf(layer, id)?.toSourceBounds())
    }
    val states = rememberAppRowStates(app)
    val notifications = environment.notifications.of(app.id)
    // The newest text goes under favourites only; list rows keep a uniform height for scrubbing (spec rule 12).
    val preview = notifications?.preview?.takeIf { layer == RowLayer.Favourites }
    val showsLabel = layer != RowLayer.Favourites || environment.showFavouriteLabels
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    DesignSystemAppRow(
        label = app.label,
        onClick = {
            environment.onLaunch(app, bounds.boundsOf(layer, id)?.toSourceBounds())
        },
        icon = { RowIcon(app, states) },
        modifier = modifier.rowChrome(environment, layer, id, alpha, openRowPopup),
        preview = preview?.let { shown -> { TappablePreviewLine(shown, openNotificationLabel, openPreview) } },
        // A suggestion carries no visible dismiss button: the row's own swipe and the App sheet's
        // "Don't suggest this app" row do that, and TalkBack gets the custom action below (maintainer, 2026-12-15).
        trailing = null,
        notificationCount = notifications?.count ?: 0,
        profileLabel = states.profileLabel,
        statusTags = states.tags,
        suspended = states.suspended,
        customActions = listOfNotNull(
            CustomAccessibilityAction(stringResource(R.string.home_app_action_options)) {
                environment.onOptions(app)
                true
            },
            CustomAccessibilityAction(stringResource(R.string.home_app_action_row_popup)) {
                openRowPopup()
                true
            },
        ) + favouriteMoveActions(environment, favouriteIndex, favouriteCount) + previewActions(
            preview,
            openNotificationLabel,
            dismissPreviewLabel,
            openPreview,
            environment.onPreviewDismiss,
        ) + suggestionActions(isSuggestion, dismissSuggestionLabel) {
            environment.onDismissSuggestion(app)
        },
        onClickLabel = stringResource(R.string.home_app_action_open),
        showLabel = showsLabel,
        notificationCountExceedsCap = notifications?.exceedsCap ?: false,
        minHeight = Sizes.HomeRowMinHeight,
        contentPadding = PaddingValues(vertical = HomeTokens.RowVerticalPadding),
    )
}

/**
 * The preview line as its own tap target: a tap on the preview itself opens the notification, not the app
 * (spec rule 17), while the row's own tap still launches the app.
 */
@Composable
private fun TappablePreviewLine(
    preview: RowNotificationPreview,
    openLabel: String,
    onOpen: (String) -> Unit,
) {
    Box(
        modifier = Modifier.clickable(role = Role.Button, onClickLabel = openLabel) {
            onOpen(preview.key)
        },
    ) {
        NotificationPreviewLine(
            text = preview.text.replace('\n', ' '),
            unread = true,
        )
    }
}

/**
 * What the column adds around a row's own layout: the scrub alpha and swipe offset, the row's window bounds for
 * the touch arbiter, the scrubbed row's highlight behind the row, and Shift+Enter for the row popup.
 */
@Composable
private fun Modifier.rowChrome(
    environment: RowEnvironment,
    layer: RowLayer,
    id: String,
    alpha: () -> Float,
    openRowPopup: () -> Unit,
): Modifier =
    graphicsLayer {
        this.alpha = alpha()
        translationX = environment.swipe.offsetOf(id)
        translationY = environment.drag.translationOf(id)
    }
        .zIndex(if (environment.drag.isDragged(id)) 1f else 0f)
        .onGloballyPositioned { environment.bounds.update(layer, id, it.boundsInWindow()) }
        .then(
            if (environment.highlighted == RowRef(layer, id)) {
                Modifier.background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
            } else {
                Modifier
            },
        )
        .onPreviewKeyEvent { event ->
            val shiftEnter = event.isShiftPressed && event.key == Key.Enter && event.type == KeyEventType.KeyUp
            if (shiftEnter) openRowPopup()
            shiftEnter
        }

@Composable
private fun RowIcon(app: AppEntry, states: AppRowStates) {
    AppIcon(
        id = app.id,
        label = app.label,
        modifier = if (states.dimmed) Modifier.graphicsLayer { alpha = DIMMED_ICON_ALPHA } else Modifier,
        size = Sizes.AppIconLarge,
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

/**
 * Material 3's opacity for disabled content, applied to the icon only: a paused-work or archived row stays tappable,
 * so its label and tags keep the full on-wallpaper contrast and the tag carries the state.
 */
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
            app = PreviewApp.copy(profileKind = ProfileKind.Work, isProfilePaused = true, isNew = true),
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
    highlighted = null,
    notifications = RowNotifications.None,
    onLaunch = { _, _ -> },
    onPreviewOpen = { _, _, _ -> },
    onPreviewDismiss = {},
    onOptions = {},
    onFolder = {},
    onRowPopup = { _, _ -> },
)
