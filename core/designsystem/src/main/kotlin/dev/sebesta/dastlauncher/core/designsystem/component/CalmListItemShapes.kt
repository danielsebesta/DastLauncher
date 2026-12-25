package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape

@Composable
internal fun calmListItemShapes(): ListItemShapes = ListItemDefaults.shapes(
    shape = RectangleShape,
    selectedShape = RectangleShape,
    pressedShape = RectangleShape,
    focusedShape = RectangleShape,
    hoveredShape = RectangleShape,
    draggedShape = RectangleShape,
)

@Composable
internal fun calmListItemColors(): ListItemColors = ListItemDefaults.colors(
    containerColor = Color.Transparent,
    disabledContainerColor = Color.Transparent,
)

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

@Composable
internal fun destructiveListItemColors(): ListItemColors {
    val error = MaterialTheme.colorScheme.error
    return ListItemDefaults.colors(
        containerColor = Color.Transparent,
        disabledContainerColor = Color.Transparent,
        contentColor = error,
        leadingContentColor = error,
        trailingContentColor = error,
    )
}
