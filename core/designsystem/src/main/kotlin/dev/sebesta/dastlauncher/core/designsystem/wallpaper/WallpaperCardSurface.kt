package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.LocalInsideWallpaperCard
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * A translucent card surface ([DastTheme.wallpaperCardContainerColor], ~80 % `surfaceContainer`) for cards
 * sitting over the home wallpaper, such as onboarding and setup cards. Corners use the expressive 20 dp outer
 * radius; there is no outline.
 *
 * Because the fill follows the active theme's `surfaceContainer` rather than the wallpaper's luminance, raw
 * [DastTheme.onWallpaperColors] can clash with it (for example light `onWallpaper` over a light-theme card on
 * a dark wallpaper). This container therefore sets `contentColor` to `onSurface` and delegates to
 * [ProvideScrimContentColors] so both `Backdrop.Surface` and `Backdrop.Wallpaper` children read `onSurface` /
 * `onSurfaceVariant` with no redundant scrim underneath.
 */
@Composable
fun WallpaperCardSurface(
    modifier: Modifier = Modifier,
    shape: Shape = roundedCornerShape(CornerRadius.SegmentedOuter),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = DastTheme.wallpaperCardContainerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        CompositionLocalProvider(LocalInsideWallpaperCard provides true) {
            ProvideScrimContentColors(onScrim = true, content = content)
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun WallpaperCardSurfacePreview() {
    DastLauncherTheme {
        WallpaperCardSurface(modifier = Modifier.padding(Spacing.Large)) {
            Text(
                text = "Setup card preview",
                modifier = Modifier.padding(Spacing.Large),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}
