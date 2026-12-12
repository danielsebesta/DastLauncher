package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** A short text tag such as "Paused" or "New". Its text is read as part of the row it sits in. */
@Composable
internal fun StatusTag(text: String, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Text(
        text = text,
        modifier = modifier
            .border(Sizes.Stroke, color, CircleShape)
            .padding(horizontal = Spacing.Small, vertical = Sizes.Stroke),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        maxLines = 1,
    )
}
