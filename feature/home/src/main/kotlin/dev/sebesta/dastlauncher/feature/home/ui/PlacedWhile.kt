package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout

/**
 * Keeps the content composed and measured but places it only while [visible] holds: an unplaced node takes no touch
 * and is left out of the accessibility tree. [visible] is read at placement, so a change only lays out again.
 */
internal fun Modifier.placedWhile(visible: () -> Boolean): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height) { if (visible()) placeable.place(0, 0) }
}
