package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/** Reads a shortcut's own icon: the app, the shortcut id and the size in pixels. */
internal typealias ShortcutIconLoader = suspend (AppEntry, String, Int) -> Bitmap?

/**
 * What a Dast Button action looks like, on the button and in its picker: a shortcut's own icon once read, the app's
 * own icon for an app action (and for a shortcut until its icon arrives or when it has none), else the glyph.
 */
@Composable
internal fun DastActionIcon(
    action: DastButtonAction,
    app: AppEntry?,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.RowIcon,
    torchOn: Boolean? = false,
    tint: Color = LocalContentColor.current,
    loadShortcutIcon: ShortcutIconLoader? = null,
) {
    val shortcutIcon = rememberShortcutIcon(action as? DastButtonAction.Shortcut, app, size, loadShortcutIcon)
    when {
        shortcutIcon != null ->
            Image(bitmap = shortcutIcon, contentDescription = null, modifier = modifier.size(size).clip(CircleShape))

        app != null -> AppIcon(id = app.id, label = app.label, modifier = modifier, size = size)

        else -> Icon(
            imageVector = action.icon(torchOn),
            contentDescription = null,
            tint = tint,
            modifier = modifier.size(size),
        )
    }
}

@Composable
private fun rememberShortcutIcon(
    shortcut: DastButtonAction.Shortcut?,
    app: AppEntry?,
    size: Dp,
    load: ShortcutIconLoader?,
): ImageBitmap? {
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val icon by produceState<ImageBitmap?>(null, shortcut, app?.id, sizePx, load) {
        value = if (shortcut != null && app != null && load != null) {
            load(app, shortcut.shortcutId, sizePx)?.asImageBitmap()
        } else {
            null
        }
    }
    return icon
}

@Preview
@Composable
private fun DastActionIconPreview() {
    DastLauncherTheme {
        DastActionIcon(action = DastButtonAction.Calendar, app = null)
    }
}
