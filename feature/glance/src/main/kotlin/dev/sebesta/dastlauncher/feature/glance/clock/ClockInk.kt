package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The colours a clock style draws with: [primary] for the main digits, [secondary] for the quieter ones and the
 * [shadow] that lifts them off a busy backdrop. A style never picks colours itself, so the same style reads on the
 * wallpaper and on a sheet.
 */
@Immutable
internal class ClockInk(val primary: Color, val secondary: Color, private val shadow: Shadow) {
    /** [base] with this ink's shadow. */
    fun style(base: TextStyle): TextStyle = base.copy(shadow = shadow)
}

/** The ink for the header: the on-wallpaper roles. */
@Composable
internal fun wallpaperInk(): ClockInk {
    val colors = DastTheme.onWallpaperColors
    return remember(colors) { ClockInk(colors.onWallpaper, colors.onWallpaperVariant, colors.shadow) }
}

/** The ink for a style preview on a sheet: the surface roles. */
@Composable
internal fun surfaceInk(): ClockInk {
    val colors = MaterialTheme.colorScheme
    return remember(colors) { ClockInk(colors.onSurface, colors.onSurfaceVariant, Shadow.None) }
}
