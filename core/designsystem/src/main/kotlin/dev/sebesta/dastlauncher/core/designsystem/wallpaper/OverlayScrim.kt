package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

// Surface text keeps at least 4.5:1 over the worst wallpaper pixel, including when native blur is unavailable.
internal const val OVERLAY_SCRIM_LIGHT_BLURRED = 0.74f
internal const val OVERLAY_SCRIM_DARK_BLURRED = 0.76f
internal const val OVERLAY_SCRIM_LIGHT_SHARP = 0.77f
internal const val OVERLAY_SCRIM_DARK_SHARP = 0.778f

private const val LIGHT_SURFACE_LUMINANCE = 0.5f

/** A tonal surface scrim for content drawn over the wallpaper. */
fun overlayScrimColor(scheme: ColorScheme, blurred: Boolean): Color {
    val light = scheme.surface.luminance() > LIGHT_SURFACE_LUMINANCE
    val alpha = when {
        light && blurred -> OVERLAY_SCRIM_LIGHT_BLURRED
        light -> OVERLAY_SCRIM_LIGHT_SHARP
        blurred -> OVERLAY_SCRIM_DARK_BLURRED
        else -> OVERLAY_SCRIM_DARK_SHARP
    }
    return scheme.surface.copy(alpha = alpha)
}

/** Draws a full-size scrim, reading [progress] in the draw phase. */
@Composable
fun OverlayScrim(scrim: Color, progress: () -> Float, modifier: Modifier = Modifier) {
    Spacer(modifier.fillMaxSize().drawBehind { drawRect(scrim, alpha = progress().coerceIn(0f, 1f)) })
}

@Preview
@Composable
private fun OverlayScrimPreview() {
    DastLauncherTheme {
        OverlayScrim(scrim = overlayScrimColor(MaterialTheme.colorScheme, blurred = true), progress = { 1f })
    }
}
