package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.outlined.RemoveCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.apppopup.R as PopupR

internal fun RowEnvironment.reorders(layer: RowLayer, favouriteIndex: Int): Boolean =
    reorderMode && layer == RowLayer.Favourites && favouriteIndex >= 0

internal fun Modifier.reorderRow(enabled: Boolean, key: String, environment: RowEnvironment): Modifier {
    val reorder = environment.favouriteReorder
    if (!enabled || reorder == null) return this
    return pointerInput(key, reorder) {
        detectDragGestures(
            onDragStart = { reorder.begin(key) },
            onDrag = { change, dragAmount ->
                change.consume()
                reorder.move(key, dragAmount.y)
            },
            onDragEnd = { reorder.end(key) },
            onDragCancel = { reorder.cancel(key) },
        )
    }
}

internal fun Modifier.rowMotion(environment: RowEnvironment, key: String, alpha: () -> Float): Modifier =
    graphicsLayer {
        val scale = lerp(1f, HomeTokens.REORDER_DRAGGED_SCALE, environment.drag.liftOf(key))
        compositingStrategy = CompositingStrategy.ModulateAlpha
        this.alpha = alpha()
        translationX = environment.swipe.offsetOf(key)
        translationY = environment.drag.translationOf(key)
        scaleX = scale
        scaleY = scale
    }

@Composable
internal fun Modifier.reorderPlate(shown: Boolean, lifted: Boolean): Modifier {
    if (!shown) return this
    val spaced = padding(vertical = HomeTokens.ReorderRowGap)
    if (!lifted) return spaced
    val plate = DastTheme.onWallpaperColors.container
    val shape = roundedCornerShape(CornerRadius.RowPlate)
    return spaced.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        onDrawBehind { repeat(LIFTED_PLATE_LAYERS) { drawOutline(outline, plate) } }
    }
}

private const val LIFTED_PLATE_LAYERS = 3

@Composable
internal fun reorderMinHeight(reorderable: Boolean): Dp {
    val height = DastTheme.listDensity.rowMinHeight
    return if (reorderable) (height - HomeTokens.ReorderRowGap * 2).coerceAtLeast(Sizes.MinTouchTarget) else height
}

internal fun reorderHandle(shown: Boolean, key: String, onRemove: (() -> Unit)? = null): (@Composable () -> Unit)? =
    if (shown) ({ ReorderTrailing(key, onRemove) }) else null

@Composable
private fun ReorderTrailing(key: String, onRemove: (() -> Unit)?, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        if (onRemove != null) {
            IconButton(onClick = onRemove, modifier = Modifier.testTag(HomeTestTags.reorderRemove(key))) {
                Icon(
                    imageVector = Icons.Outlined.RemoveCircleOutline,
                    contentDescription = stringResource(PopupR.string.apppopup_remove_favourite),
                    tint = DastTheme.onWallpaperColors.onWallpaper,
                )
            }
        }
        ReorderHandle(Modifier.testTag(HomeTestTags.reorderHandle(key)))
    }
}

@Composable
internal fun ReorderHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(width = Sizes.MinTouchTarget, height = DastTheme.listDensity.iconSize),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.DragHandle,
            contentDescription = null,
            tint = DastTheme.onWallpaperColors.onWallpaperVariant,
        )
    }
}

@Preview
@Composable
private fun ReorderHandlePreview() {
    DastLauncherTheme {
        ReorderHandle()
    }
}
