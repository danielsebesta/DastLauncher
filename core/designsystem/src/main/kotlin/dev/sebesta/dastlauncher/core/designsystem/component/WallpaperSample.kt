package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun WallpaperSample(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val found = DastTheme.wallpaperHint.colors
    val scheme = MaterialTheme.colorScheme
    val veil = DastTheme.onWallpaperColors.scrim
    val colors = remember(found, scheme) {
        wallpaperSampleColors(found.ifEmpty { listOf(scheme.primaryContainer, scheme.tertiaryContainer) })
    }
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .drawWithCache {
                val brush = Brush.linearGradient(colors)
                onDrawBehind {
                    drawRect(brush)
                    drawRect(veil)
                }
            },
        content = content,
    )
}

internal fun wallpaperSampleColors(found: List<Color>): List<Color> =
    if (found.size > 1) found else listOf(found.first(), lerp(found.first(), Color.Black, SINGLE_COLOUR_SHADE))

private const val SINGLE_COLOUR_SHADE = 0.35f

@Preview
@Composable
private fun WallpaperSamplePreview() {
    DastLauncherTheme {
        WallpaperSample(Modifier.size(200.dp)) {
            Text("Home", Modifier.padding(Spacing.Large), color = DastTheme.onWallpaperColors.onWallpaper)
        }
    }
}
