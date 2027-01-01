package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutImage

@Composable
internal fun ShortcutIcon(
    shortcutId: String,
    label: String,
    load: (suspend (shortcutId: String, sizePx: Int) -> ShortcutImage?)?,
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

        is LoadedIcon.Shown -> AppIcon(
            label = label,
            modifier = modifier,
            shape = AppIconShape.Circle,
            themed = shown.image.themed,
        ) {
            Image(bitmap = shown.image.bitmap, contentDescription = null)
        }
    }
}

private sealed interface LoadedIcon {
    data object Reading : LoadedIcon

    data object Missing : LoadedIcon

    data class Shown(val image: ShortcutImage) : LoadedIcon
}

@Preview
@Composable
private fun ShortcutIconPreview() {
    DastLauncherTheme {
        ShortcutIcon(shortcutId = "dm", label = "Alice", load = null)
    }
}
