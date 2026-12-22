package dev.sebesta.dastlauncher.feature.search

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.offset
import dev.sebesta.dastlauncher.core.designsystem.systembars.imeTargetInsets

@Composable
internal fun Modifier.searchWindowInsetsPadding(
    fieldAtBottom: Boolean,
    statusBars: WindowInsets = WindowInsets.statusBars,
    navigationBars: WindowInsets = WindowInsets.navigationBars,
    displayCutout: WindowInsets = WindowInsets.displayCutout,
    ime: WindowInsets = WindowInsets.ime,
    imeTarget: WindowInsets = imeTargetInsets(),
): Modifier {
    val topAndSides = statusBars.union(navigationBars).union(displayCutout)
    val atRest = navigationBars.union(displayCutout)
    val moving = atRest.union(ime)
    val settled = atRest.union(imeTarget)
    return layout { measurable, constraints ->
        val left = topAndSides.getLeft(this, layoutDirection)
        val right = topAndSides.getRight(this, layoutDirection)
        val top = topAndSides.getTop(this)
        val bottomPad = settled.getBottom(this)
        val horizontal = left + right
        val vertical = top + bottomPad
        val placeable = measurable.measure(constraints.offset(-horizontal, -vertical))
        layout(
            width = (placeable.width + horizontal).coerceIn(constraints.minWidth, constraints.maxWidth),
            height = (placeable.height + vertical).coerceIn(constraints.minHeight, constraints.maxHeight),
        ) {
            placeable.placeWithLayer(x = left, y = top) {
                translationY = if (fieldAtBottom) (bottomPad - moving.getBottom(this)).toFloat() else 0f
            }
        }
    }
}
