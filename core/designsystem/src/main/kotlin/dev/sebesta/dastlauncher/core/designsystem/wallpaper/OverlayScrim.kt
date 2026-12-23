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

private const val OVERLAY_SCRIM_LIGHT = 0.77f
private const val OVERLAY_SCRIM_DARK = 0.778f

private const val LIGHT_SURFACE_LUMINANCE = 0.5f

fun overlayScrimColor(scheme: ColorScheme): Color {
    val light = scheme.surface.luminance() > LIGHT_SURFACE_LUMINANCE
    return scheme.surface.copy(alpha = if (light) OVERLAY_SCRIM_LIGHT else OVERLAY_SCRIM_DARK)
}

@Composable
fun OverlayScrim(progress: () -> Float, modifier: Modifier = Modifier) {
    val scrim = overlayScrimColor(MaterialTheme.colorScheme)
    Spacer(modifier.fillMaxSize().drawBehind { drawRect(scrim, alpha = progress().coerceIn(0f, 1f)) })
}

@Preview
@Composable
private fun OverlayScrimPreview() {
    DastLauncherTheme {
        OverlayScrim(progress = { 1f })
    }
}
