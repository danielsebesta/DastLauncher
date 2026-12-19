package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape

/** Settings rows keep one shape in every state: settings stay calm, without the expressive press morph. */
@Composable
internal fun calmListItemShapes(): ListItemShapes = ListItemDefaults.shapes(
    shape = RectangleShape,
    selectedShape = RectangleShape,
    pressedShape = RectangleShape,
    focusedShape = RectangleShape,
    hoveredShape = RectangleShape,
    draggedShape = RectangleShape,
)

/**
 * Transparent container colours so settings rows inherit the surface or [SegmentedCardGroup] card behind them.
 */
@Composable
internal fun calmListItemColors(): ListItemColors = ListItemDefaults.colors(
    containerColor = Color.Transparent,
    // The card behind the row is the group's; a disabled row must not paint over it with its own surface.
    disabledContainerColor = Color.Transparent,
)

/** The row in use among choices: `secondaryContainer` with its own content colour, as a selected connected button. */
@Composable
internal fun highlightedListItemColors(): ListItemColors {
    val scheme = MaterialTheme.colorScheme
    return ListItemDefaults.colors(
        containerColor = scheme.secondaryContainer,
        headlineColor = scheme.onSecondaryContainer,
        supportingColor = scheme.onSecondaryContainer,
        leadingIconColor = scheme.onSecondaryContainer,
        trailingIconColor = scheme.onSecondaryContainer,
    )
}

/** A row that removes something: `error` title and icons on the transparent settings container. */
@Composable
internal fun destructiveListItemColors(): ListItemColors {
    val error = MaterialTheme.colorScheme.error
    return ListItemDefaults.colors(
        containerColor = Color.Transparent,
        headlineColor = error,
        leadingIconColor = error,
        trailingIconColor = error,
    )
}
