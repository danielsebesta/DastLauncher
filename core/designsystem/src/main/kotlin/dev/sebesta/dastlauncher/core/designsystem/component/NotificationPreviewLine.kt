package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun NotificationPreviewLine(
    text: String,
    unread: Boolean,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        if (unread) R.string.designsystem_unread_notification else R.string.designsystem_notification,
        text.replace('\n', ' '),
    )
    val title = text.substringBefore('\n')
    val body = text.substringAfter('\n', missingDelimiterValue = "").replace('\n', ' ')
    Column(modifier = modifier.clearAndSetSemantics { contentDescription = description }) {
        PreviewText(title, DastTheme.onWallpaperColors.onWallpaper, maxLines = 1)
        if (body.isNotBlank()) {
            PreviewText(body, DastTheme.onWallpaperColors.onWallpaperVariant, maxLines = 2)
        }
    }
}

@Composable
private fun PreviewText(text: String, color: Color, maxLines: Int) {
    Text(
        text = text,
        style = DastTheme.onWallpaperColors.shadowed(MaterialTheme.typography.bodyMedium),
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
