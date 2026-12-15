package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The newest notification under an app's row: one line of text on the wallpaper. Unread is shown by a filled
 * marker and read by a hollow one, so the state never depends on colour alone.
 */
@Composable
fun NotificationPreviewLine(
    text: String,
    unread: Boolean,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        if (unread) R.string.designsystem_unread_notification else R.string.designsystem_notification,
        text,
    )
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        UnreadMarker(unread = unread)
        Text(
            text = text,
            // Straight on the wallpaper: the shadow, not a scrim, carries the line at rest.
            style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyMedium),
            color = DastTheme.onWallpaperColors.onWallpaperVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UnreadMarker(unread: Boolean) {
    val colors = DastTheme.onWallpaperColors
    val marker = Modifier.size(Sizes.UnreadMarker)
    Box(
        modifier = if (unread) {
            marker.background(colors.onWallpaper, CircleShape)
        } else {
            marker.border(Sizes.StrokeThick, colors.onWallpaperVariant, CircleShape)
        },
    )
}
