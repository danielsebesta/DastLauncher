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
