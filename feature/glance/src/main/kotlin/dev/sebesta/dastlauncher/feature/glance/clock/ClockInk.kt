package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.GLANCE_CLOCK_MUTED_ALPHA

@Immutable
internal class ClockInk(val primary: Color, val muted: Color, private val shadow: Shadow) {
    fun style(base: TextStyle): TextStyle = base.copy(shadow = shadow)

    fun withoutShadow(): ClockInk = ClockInk(primary, muted, Shadow.None)
}

@Composable
internal fun wallpaperInk(): ClockInk {
    val colors = DastTheme.onWallpaperColors
    return remember(colors) {
        ClockInk(colors.onWallpaper, colors.onWallpaperMuted, colors.shadow)
    }
}

@Composable
internal fun surfaceInk(): ClockInk {
    val colors = MaterialTheme.colorScheme
    return remember(colors) {
        ClockInk(
            colors.onSurface,
            colors.onSurface.copy(alpha = GLANCE_CLOCK_MUTED_ALPHA),
            Shadow.None,
        )
    }
}
