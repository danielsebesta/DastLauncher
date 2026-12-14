package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * A shortcut's own icon, a circle like a contact's photo, read through [load]. While the read runs the place stays
 * empty, so a cached icon does not flash a letter first; the letter stands in only when there is no icon.
 */
@Composable
internal fun ShortcutIcon(
    shortcutId: String,
    label: String,
    load: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)?,
    modifier: Modifier = Modifier,
) {
    val sizePx = with(LocalDensity.current) { Sizes.AppIcon.roundToPx() }
    val currentLoad by rememberUpdatedState(load)
    val icon by produceState<LoadedIcon>(
        initialValue = if (load == null) LoadedIcon.Missing else LoadedIcon.Reading,
        shortcutId,
        sizePx,
    ) {
        value = currentLoad?.invoke(shortcutId, sizePx)?.let(LoadedIcon::Shown) ?: LoadedIcon.Missing
    }
    when (val shown = icon) {
        LoadedIcon.Reading -> Spacer(modifier.size(Sizes.AppIcon))

        LoadedIcon.Missing -> LetterIcon(label = label, profile = ProfileKind.Personal, modifier = modifier)

        is LoadedIcon.Shown -> Image(
            bitmap = shown.bitmap,
            contentDescription = null,
            modifier = modifier.size(Sizes.AppIcon).clip(CircleShape),
        )
    }
}

private sealed interface LoadedIcon {
    data object Reading : LoadedIcon

    data object Missing : LoadedIcon

    data class Shown(val bitmap: ImageBitmap) : LoadedIcon
}

@Preview
@Composable
private fun ShortcutIconPreview() {
    DastLauncherTheme {
        ShortcutIcon(shortcutId = "dm", label = "Alice", load = null)
    }
}
