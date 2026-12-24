package dev.sebesta.dastlauncher.feature.widgets.ui

import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.drawable.toBitmap
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun WidgetThumbnail(info: AppWidgetProviderInfo?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val picture by produceState<ImageBitmap?>(initialValue = null, info?.provider) {
        value = info?.let { withContext(Dispatchers.IO) { it.picture(context) } }
    }
    Box(
        modifier
            .size(WidgetTokens.ThumbnailWidth, WidgetTokens.ThumbnailHeight)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(Spacing.ExtraSmall),
        contentAlignment = Alignment.Center,
    ) {
        val shown = picture
        if (shown == null) {
            Icon(Icons.Outlined.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Image(bitmap = shown, contentDescription = null)
        }
    }
}

private fun AppWidgetProviderInfo.picture(context: Context): ImageBitmap? = runCatching {
    val density = context.resources.displayMetrics.densityDpi
    (loadPreviewImage(context, density) ?: loadIcon(context, density))?.toBitmap()?.asImageBitmap()
}.getOrNull()

@Preview
@Composable
private fun WidgetThumbnailPreview() {
    DastLauncherTheme { WidgetThumbnail(info = null) }
}
