package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * A short text tag such as "Paused" or "New". Its text is read as part of the row it sits in.
 *
 * With an [icon] the tag is decorative: the glyph and word are hidden from accessibility (the
 * surrounding row states the same in its own description) and the colour comes from
 * [LocalContentColor], so callers tint it by providing e.g. `onSurfaceVariant`. Without an icon
 * the tag is plain text in the current content colour.
 */
@Composable
fun StatusTag(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val color = LocalContentColor.current
    if (icon == null) {
        Text(
            text = text,
            modifier = modifier
                .border(Sizes.Stroke, color, CircleShape)
                .padding(horizontal = Spacing.Small, vertical = Sizes.Stroke),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
        )
    } else {
        Row(
            modifier = modifier
                .clearAndSetSemantics { hideFromAccessibility() }
                .border(Sizes.Stroke, color, CircleShape)
                .padding(horizontal = Spacing.Small, vertical = Sizes.Stroke),
            horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Sizes.ProfileBadge),
                tint = color,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
