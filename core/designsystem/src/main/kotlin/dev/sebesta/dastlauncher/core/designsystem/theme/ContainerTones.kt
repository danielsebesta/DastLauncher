package dev.sebesta.dastlauncher.core.designsystem.theme

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The tone 30 and tone 90 of each accent palette: the two steps a calm container pair is built from. The dark theme
 * puts the glyph in tone 90 on a tone 30 container, the light theme the other way round, so a container is a quiet
 * tint of the accent and its content stays legible on it (about 7:1).
 */
@Immutable
internal data class ContainerTones(
    val primary30: Color,
    val primary90: Color,
    val secondary30: Color,
    val secondary90: Color,
    val tertiary30: Color,
    val tertiary90: Color,
)

/**
 * The platform's wallpaper palettes. The shade resources are numbered by lightness, so shade 700 is tone 30 and shade
 * 100 is tone 90 on every release since API 31, whatever spec the platform's own role colours follow.
 */
@RequiresApi(Build.VERSION_CODES.S)
internal fun platformContainerTones(context: Context): ContainerTones = ContainerTones(
    primary30 = Color(context.getColor(android.R.color.system_accent1_700)),
    primary90 = Color(context.getColor(android.R.color.system_accent1_100)),
    secondary30 = Color(context.getColor(android.R.color.system_accent2_700)),
    secondary90 = Color(context.getColor(android.R.color.system_accent2_100)),
    tertiary30 = Color(context.getColor(android.R.color.system_accent3_700)),
    tertiary90 = Color(context.getColor(android.R.color.system_accent3_100)),
)

/**
 * The accent containers rebuilt from [tones] as tonal pairs. From API 36 the platform's dynamic scheme follows the
 * 2025 colour spec, which in the dark theme picks the most saturated tone for a container (around tone 50 to 67) and
 * pairs it with black content: a themed icon plate, the Dast Button and the search button then read as bright filled
 * buttons with black glyphs. The calm tonal pair is what the launcher's surfaces are designed for, in both themes.
 */
internal fun ColorScheme.withTonalContainers(tones: ContainerTones, darkTheme: Boolean): ColorScheme = if (darkTheme) {
    copy(
        primaryContainer = tones.primary30,
        onPrimaryContainer = tones.primary90,
        secondaryContainer = tones.secondary30,
        onSecondaryContainer = tones.secondary90,
        tertiaryContainer = tones.tertiary30,
        onTertiaryContainer = tones.tertiary90,
    )
} else {
    copy(
        primaryContainer = tones.primary90,
        onPrimaryContainer = tones.primary30,
        secondaryContainer = tones.secondary90,
        onSecondaryContainer = tones.secondary30,
        tertiaryContainer = tones.tertiary90,
        onTertiaryContainer = tones.tertiary30,
    )
}
