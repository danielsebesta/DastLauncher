package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInVertically
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutVertically
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The soft top scrim under the status bar: a vertical gradient from the on-wallpaper top-scrim tone at the top
 * edge to transparent over the status-bar height plus [Spacing.ExtraLarge], so the status-bar icons stay readable
 * over a bright wallpaper sky. Drawn above the wallpaper and below the column; only while the status bar itself is
 * shown (the "Hide status bar" setting, parity C10).
 */
@Composable
internal fun StatusBarScrim(visible: Boolean, modifier: Modifier = Modifier) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val density = LocalDensity.current
    val statusBarHeight = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val color = DastTheme.onWallpaperColors.topScrim
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        // The scrim belongs to the top edge, so it drops in from above it and leaves the same way.
        enter = spatialSlideInVertically(effects, spatial) { fullHeight -> -fullHeight },
        exit = spatialSlideOutVertically(effects, spatial) { fullHeight -> -fullHeight },
        label = "status bar scrim",
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(statusBarHeight + Spacing.ExtraLarge)
                .background(Brush.verticalGradient(listOf(color, color.copy(alpha = 0f)))),
        )
    }
}

@Preview(widthDp = 360, heightDp = 120)
@Composable
private fun StatusBarScrimPreview() {
    DastLauncherTheme {
        StatusBarScrim(visible = true)
    }
}

@Preview(widthDp = 360, heightDp = 120)
@Composable
private fun StatusBarScrimHiddenPreview() {
    DastLauncherTheme {
        StatusBarScrim(visible = false)
    }
}
