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

/**
 * Pads the search surface by the raw system bar, cutout and IME insets directly in layout, bypassing Compose's
 * consumed-insets chain (`ModifierLocalConsumedWindowInsets`) so parent layers in Home's window cannot zero them out.
 */
@Composable
internal fun Modifier.searchWindowInsetsPadding(
    statusBars: WindowInsets = WindowInsets.statusBars,
    navigationBars: WindowInsets = WindowInsets.navigationBars,
    displayCutout: WindowInsets = WindowInsets.displayCutout,
    ime: WindowInsets = WindowInsets.ime,
): Modifier {
    val topAndSides = statusBars.union(navigationBars).union(displayCutout)
    val bottom = navigationBars.union(displayCutout).union(ime)
    return layout { measurable, constraints ->
        val left = topAndSides.getLeft(this, layoutDirection)
        val right = topAndSides.getRight(this, layoutDirection)
        val top = topAndSides.getTop(this)
        val bottomPad = bottom.getBottom(this)
        val horizontal = left + right
        val vertical = top + bottomPad
        val placeable = measurable.measure(constraints.offset(-horizontal, -vertical))
        layout(
            width = (placeable.width + horizontal).coerceIn(constraints.minWidth, constraints.maxWidth),
            height = (placeable.height + vertical).coerceIn(constraints.minHeight, constraints.maxHeight),
        ) {
            placeable.place(x = left, y = top)
        }
    }
}
