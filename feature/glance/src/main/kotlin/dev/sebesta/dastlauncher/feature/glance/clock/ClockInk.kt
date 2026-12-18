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

/**
 * The colours a clock style draws with: [primary] for the main digits, [muted] for the quieter ones and [shadow]
 * that lifts them off a busy backdrop. A style never picks colours itself, so the same style reads on the wallpaper
 * and on a sheet.
 */
@Immutable
internal class ClockInk(val primary: Color, val muted: Color, private val shadow: Shadow) {
    /** [base] with this ink's shadow. */
    fun style(base: TextStyle): TextStyle = base.copy(shadow = shadow)
}

/** The ink for the header: the on-wallpaper roles, whose muted tone keeps 3:1 over a mid-tone wallpaper too. */
@Composable
internal fun wallpaperInk(): ClockInk {
    val colors = DastTheme.onWallpaperColors
    return remember(colors) {
        ClockInk(colors.onWallpaper, colors.onWallpaperMuted, colors.shadow)
    }
}

/** The ink for a style preview on a sheet: the surface roles. */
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
