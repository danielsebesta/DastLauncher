package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationCountBadge
import dev.sebesta.dastlauncher.core.designsystem.component.NotificationPreviewLine
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.component.StatusTag
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.onWallpaperScrim
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.ProvideAppIconLoader
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import kotlinx.coroutines.CoroutineScope
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR

/**
 * One app, as a favourite or in the list: the icon at the left, the label right of it. The tap target is the whole
 * width of the row; the row is left-aligned whichever the thumb side is (home and rail spec rule 6).
 */
@Composable
internal fun AppRow(
    app: AppEntry,
    layer: RowLayer,
    environment: RowEnvironment,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val id = rowId(app.id)
    val bounds = environment.bounds
    val optionsLabel = stringResource(R.string.home_app_action_options)
    val rowPopupLabel = stringResource(R.string.home_app_action_row_popup)
    val openRowPopup = {
        bounds.boundsOf(layer, id)?.let { environment.onRowPopup(app, it.toSourceBounds()) }
    }
    val states = rememberAppRowStates(app)
    val notifications = environment.notifications.of(app.id)
    // The newest text goes under favourites only; list rows keep a uniform height for scrubbing (spec rule 12).
    val preview = notifications?.preview?.takeIf { layer == RowLayer.Favourites }
    val showsLabel = layer != RowLayer.Favourites || environment.showFavouriteLabels
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.HomeRowMinHeight)
            .graphicsLayer {
                this.alpha = alpha()
                translationX = environment.swipe.offsetOf(id)
            }
            .onGloballyPositioned { bounds.update(layer, id, it.boundsInWindow()) }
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
            .clickable(onClickLabel = stringResource(R.string.home_app_action_open)) {
                environment.onLaunch(app, bounds.boundsOf(layer, id)?.toSourceBounds())
            }
            .semantics {
                if (!showsLabel) contentDescription = app.label
                states.spoken?.let { stateDescription = it }
                customActions = listOf(
                    CustomAccessibilityAction(optionsLabel) {
                        environment.onOptions(app)
                        true
                    },
                    CustomAccessibilityAction(rowPopupLabel) {
                        openRowPopup()
                        true
                    },
                )
            }
            .padding(vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = Arrangement.Absolute.Left,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppRowContent(app, states, showsLabel, preview, notifications)
    }
}

@Composable
private fun RowScope.AppRowContent(
    app: AppEntry,
    states: AppRowStates,
    showsLabel: Boolean,
    preview: RowNotificationPreview?,
    notifications: AppNotifications?,
) {
    RowIcon(app, states.showsWorkBadge, states.suspended, states.dimmed)
    if (showsLabel) AppRowText(app.label, states.tags, preview, states.suspended, Modifier.weight(1f, fill = false))
    NotificationBadge(notifications)
}

@Composable
private fun NotificationBadge(notifications: AppNotifications?) {
    if (notifications == null || notifications.count <= 0) return
    NotificationCountBadge(count = notifications.count, exceedsCap = notifications.exceedsCap)
}

@Composable
private fun AppRowText(
    label: String,
    tags: List<String>,
    preview: RowNotificationPreview?,
    suspended: Boolean,
    modifier: Modifier = Modifier,
) {
    // The resolver's scrim sits behind the text only when the wallpaper needs it; the text shadow lifts the rest.
    val wallpaperColors = DastTheme.onWallpaperColors
    Column(
        modifier.padding(start = HomeTokens.IconLabelGap).onWallpaperScrim(),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = label,
            style = wallpaperColors.shadowed(
                MaterialTheme.typography.bodyLarge.copy(
                    fontSize = HomeTokens.RowLabelSize,
                    lineHeight = HomeTokens.RowLabelLineHeight,
                ),
            ),
            color = if (suspended) wallpaperColors.onWallpaperVariant else wallpaperColors.onWallpaper,
            textAlign = TextAlign.Start,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
        )
        if (tags.isNotEmpty()) {
            CompositionLocalProvider(LocalContentColor provides wallpaperColors.onWallpaperVariant) {
                FlowRow(horizontalArrangement = Arrangement.Absolute.Left) {
                    // The row's state description speaks the tags, so the tags themselves stay silent.
                    tags.forEach { tag ->
                        StatusTag(tag, Modifier.clearAndSetSemantics {}.padding(end = HomeTokens.TagGap))
                    }
                }
            }
        }
        if (preview != null) {
            NotificationPreviewLine(
                text = preview.text.replace('\n', ' '),
                unread = true,
                modifier = Modifier.padding(top = HomeTokens.TagGap),
            )
        }
    }
}

@Composable
private fun RowIcon(app: AppEntry, showsWorkBadge: Boolean, suspended: Boolean, dimmed: Boolean) {
    AppIcon(
        id = app.id,
        label = app.label,
        modifier = if (dimmed) Modifier.graphicsLayer { alpha = DIMMED_ICON_ALPHA } else Modifier,
        size = Sizes.AppIconLarge,
        desaturated = suspended,
        badge = if (showsWorkBadge) {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        } else {
            null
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
    onOptions = {},
    onFolder = {},
    onRowPopup = { _, _ -> },
)
