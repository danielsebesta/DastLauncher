package dev.sebesta.dastlauncher.feature.home.ui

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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon

internal typealias ShortcutIconLoader = suspend (AppEntry, String, Int) -> ShortcutRowIcon?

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
        shortcutIcon != null && shortcutIcon.themed ->
            Image(
                bitmap = shortcutIcon.bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = modifier.size(size),
                colorFilter = ColorFilter.tint(tint),
            )

        shortcutIcon != null ->
            Image(
                bitmap = shortcutIcon.bitmap.asImageBitmap(),
                contentDescription = null,
                modifier = modifier.size(size).clip(CircleShape).greyInMonochrome(),
            )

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
): ShortcutRowIcon? {
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val icon by produceState<ShortcutRowIcon?>(null, shortcut, app?.id, sizePx, load) {
        value = if (shortcut != null && app != null && load != null) {
            load(app, shortcut.shortcutId, sizePx)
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
