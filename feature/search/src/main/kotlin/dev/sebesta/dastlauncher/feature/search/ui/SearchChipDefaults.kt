package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ChipColors
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

/**
 * One chip look for the whole search screen (polish audit S6): fully rounded, tonal, no outline. A resting chip is a
 * `surfaceContainerHigh` pill, the field's own container role; the chosen filter and the best-match action take
 * `secondaryContainer`, the role of the best-match row, and always add an icon so the state is never colour alone.
 */
internal object SearchChipDefaults {
    val shape: Shape = CircleShape

    @Composable
    fun filterColors(): SelectableChipColors = FilterChipDefaults.filterChipColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
        selectedLeadingIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    @Composable
    fun actionColors(highlighted: Boolean): ChipColors = AssistChipDefaults.assistChipColors(
        containerColor = if (highlighted) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        labelColor = if (highlighted) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        leadingIconContentColor = if (highlighted) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    )
}
