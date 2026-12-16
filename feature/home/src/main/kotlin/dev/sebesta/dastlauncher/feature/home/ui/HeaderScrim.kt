package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The glance header's share of the wallpaper layer: the on-wallpaper header scrim from the top edge down to [bottom],
 * the header's lower edge in this layer's coordinates, then fading out over [fade] pixels. It is full width and
 * has no shape, so it reads as shading of the wallpaper rather than a plate behind the text. Where every colour the
 * wallpaper reports already reads with a wide margin the role is transparent and nothing is drawn (night lane, bug 8).
 *
 * It moves up by [shift] and fades by [alpha] together with the header.
 */
@Composable
internal fun HeaderScrim(
    bottom: () -> Float,
    fade: Float,
    shift: () -> Float,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val color = DastTheme.onWallpaperColors.headerScrim
    if (color.alpha <= 0f) return
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = -shift()
                this.alpha = alpha()
            }
            .drawBehind {
                val end = (bottom() + fade).coerceAtLeast(fade).coerceAtLeast(1f)
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to color,
                        (end - fade) / end to color,
                        1f to color.copy(alpha = 0f),
                        endY = end,
                    ),
                    size = size.copy(height = end.coerceAtMost(size.height)),
                )
            },
    )
}

/**
 * Home's header scrim: solid down to the header's lower edge, fading out across the gap under it and as far again
 * over the first row, and moving and fading with the header. Composed first in the surface, under the list scrim and
 * the column, so it shades only the wallpaper.
 */
@Composable
internal fun HeaderScrim(scene: HomeScene, modifier: Modifier = Modifier) {
    val metrics = scene.metrics
    HeaderScrim(
        bottom = { metrics.topLine - metrics.headerGap },
        fade = 2 * metrics.headerGap,
        shift = { scene.headerShift() },
        alpha = scene.headerAlpha(),
        modifier = modifier,
    )
}

@Preview(widthDp = 360, heightDp = 240)
@Composable
private fun HeaderScrimPreview() {
    DastLauncherTheme {
        // The preview theme reports no wallpaper colours, so the role assumes the worst pixel and draws.
        val fade = with(LocalDensity.current) { Spacing.ExtraLarge.toPx() }
        HeaderScrim(bottom = { HEADER_PREVIEW_BOTTOM }, fade = fade, shift = { 0f }, alpha = { 1f })
    }
}

private const val HEADER_PREVIEW_BOTTOM = 360f
