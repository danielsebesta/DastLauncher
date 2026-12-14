package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.sebesta.dastlauncher.core.model.AppEntry

/**
 * Binds [load] to one entry, in the form the sheet and the popup take. It is remembered per entry, so a recomposition
 * does not start the icon reads again.
 */
@Composable
internal fun rememberShortcutIcons(
    app: AppEntry,
    load: (suspend (AppEntry, String, Int) -> Bitmap?)?,
): (suspend (String, Int) -> ImageBitmap?)? = remember(app.id, load) {
    load?.let { read -> { shortcutId: String, sizePx: Int -> read(app, shortcutId, sizePx)?.asImageBitmap() } }
}
