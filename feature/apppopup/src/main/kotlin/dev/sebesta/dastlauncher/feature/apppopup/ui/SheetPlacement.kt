package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetFrame

/**
 * The material sheet is centred. Thumb side is a physical edge, so the sheet is measured at its
 * frame width and placed from the left of the window.
 */
internal fun Modifier.thumbSideSheet(frame: SheetFrame): Modifier = layout { measurable, constraints ->
    if (constraints.maxWidth == Constraints.Infinity) {
        val placeable = measurable.measure(constraints)
        layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    } else {
        val sheetWidth = frame.width.roundToPx().coerceIn(0, constraints.maxWidth)
        val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = sheetWidth))
        val maxX = (constraints.maxWidth - placeable.width).coerceAtLeast(0)
        val x = frame.x.roundToPx().coerceIn(0, maxX)
        layout(constraints.maxWidth, placeable.height) { placeable.place(x, 0) }
    }
}
