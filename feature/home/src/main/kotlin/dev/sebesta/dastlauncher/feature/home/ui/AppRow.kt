package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.AppKey
import dev.sebesta.dastlauncher.feature.home.data.HomeApp
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import kotlinx.coroutines.CoroutineScope

/**
 * One app, as a favourite or in the list. The tap target is the whole width of the row; the row is aligned toward
 * the thumb side by physical edge (home and rail spec rule 6).
 */
@Composable
internal fun AppRow(
    app: HomeApp,
    layer: RowLayer,
    environment: RowEnvironment,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val id = rowId(app.key)
    val bounds = environment.bounds
    val onThumbRight = environment.thumbSide == ThumbSide.Right
    val optionsLabel = stringResource(R.string.home_app_action_options)
    DisposableEffect(layer, id) { onDispose { bounds.remove(layer, id) } }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HomeTokens.RowMinHeight)
            .graphicsLayer {
                this.alpha = alpha()
                translationX = environment.swipe.offsetOf(id)
            }
            .onGloballyPositioned { bounds.update(layer, id, it.boundsInWindow()) }
            .then(
                if (environment.highlightedId == id) {
                    Modifier.background(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.shapes.large)
                } else {
                    Modifier
                },
            )
            .clickable(onClickLabel = stringResource(R.string.home_app_action_open)) {
                environment.onLaunch(app, bounds.boundsOf(layer, id)?.toSourceBounds())
            }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(optionsLabel) {
                        environment.onOptions(app)
                        true
                    },
                )
            }
            .padding(vertical = HomeTokens.RowVerticalPadding),
        horizontalArrangement = if (onThumbRight) Arrangement.Absolute.Right else Arrangement.Absolute.Left,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!onThumbRight) AppIconPlaceholder(app.label)
        Text(
            text = app.label,
            style = MaterialTheme.typography.titleLarge,
            color = onWallpaper(),
            textAlign = if (onThumbRight) TextAlign.Right else TextAlign.Left,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            modifier = Modifier.weight(1f, fill = false).padding(horizontal = HomeTokens.RowHorizontalPadding),
        )
        if (onThumbRight) AppIconPlaceholder(app.label)
    }
}

/** Stands in for the app icon until the icon loader lands. */
@Composable
private fun AppIconPlaceholder(label: String) {
    Box(
        modifier = Modifier
            .size(HomeTokens.AppIconSize)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = HomeApp(AppKey("preview", "Main", 0), "Messages"),
            layer = RowLayer.Favourites,
            environment = previewEnvironment(scope, ThumbSide.Right),
            alpha = { 1f },
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun AppRowLeftThumbPreview() {
    DastLauncherTheme {
        val scope = rememberCoroutineScope()
        AppRow(
            app = HomeApp(AppKey("preview", "Main", 0), "Messages"),
            layer = RowLayer.Favourites,
            environment = previewEnvironment(scope, ThumbSide.Left),
            alpha = { 1f },
        )
    }
}

internal fun previewEnvironment(scope: CoroutineScope, thumbSide: ThumbSide) = RowEnvironment(
    thumbSide = thumbSide,
    bounds = RowBoundsRegistry(),
    swipe = RowSwipeState(scope),
    highlightedId = null,
    onLaunch = { _, _ -> },
    onOptions = {},
)
