package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.offset

internal fun Modifier.verticalPaddingWhenShown(vertical: Dp): Modifier = layout { measurable, constraints ->
    val padding = vertical.roundToPx()
    val placeable = measurable.measure(constraints.offset(vertical = -2 * padding))
    if (placeable.height == 0) {
        layout(placeable.width, 0) {}
    } else {
        val height = constraints.constrainHeight(placeable.height + 2 * padding)
        layout(placeable.width, height) { placeable.place(0, padding) }
    }
}
