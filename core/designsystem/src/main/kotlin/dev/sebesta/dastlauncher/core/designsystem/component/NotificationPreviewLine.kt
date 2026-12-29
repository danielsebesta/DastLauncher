package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun NotificationPreviewLine(
    title: String,
    text: String,
    unread: Boolean,
    modifier: Modifier = Modifier,
    avatar: (@Composable () -> Unit)? = null,
) {
    val body = text.replace('\n', ' ')
    val description = stringResource(
        if (unread) R.string.designsystem_unread_notification else R.string.designsystem_notification,
        listOf(title, body).filter { it.isNotBlank() }.joinToString(": "),
    )
    val colors = DastTheme.onWallpaperColors
    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = description
        }.padding(top = Spacing.ExtraSmall),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            avatar?.invoke()
            if (title.isNotBlank()) {
                PreviewText(title, colors.onWallpaper, maxLines = 1, weight = FontWeight.SemiBold)
            } else {
                PreviewText(body, colors.onWallpaper, maxLines = 2)
            }
        }
        if (title.isNotBlank() && body.isNotBlank()) PreviewText(body, colors.onWallpaperVariant, maxLines = 2)
    }
}

@Composable
private fun PreviewText(text: String, color: Color, maxLines: Int, weight: FontWeight? = null) {
    Text(
        text = text,
        style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyMedium),
        color = color,
        fontWeight = weight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview
@Composable
private fun NotificationPreviewLinePreview() {
    DastLauncherTheme { NotificationPreviewLine(title = "Alice", text = "See you at seven", unread = true) }
}
