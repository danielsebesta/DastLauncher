package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.offset

/**
 * [vertical] padding above and below the content only while the content has a height: a slot that may draw nothing,
 * such as the setup cards once the last one is dismissed, then takes no room at all. A plain padding left 16 dp of
 * empty wallpaper between the header and the favourites (polish audit, 2026-12-15).
 */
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
