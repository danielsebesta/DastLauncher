package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutImage
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon

@Composable
internal fun rememberShortcutIcons(
    app: AppEntry,
    load: (suspend (AppEntry, String, Int) -> ShortcutRowIcon?)?,
): (suspend (String, Int) -> ShortcutImage?)? = remember(app.id, load) {
    load?.let { read ->
        { shortcutId: String, sizePx: Int ->
            read(app, shortcutId, sizePx)?.let { ShortcutImage(it.bitmap.asImageBitmap(), it.themed) }
        }
    }
}
