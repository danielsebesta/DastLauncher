package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

/**
 * How the dot-matrix clock style draws its dots. Only that style reads these; every other style ignores them, so
 * they can stay set while another style is chosen and come back with the dots.
 *
 * @property brightnessPercent how strongly a lit dot glows, as a percentage of the accent colour. The floor keeps
 *   the time readable on a bright wallpaper instead of letting it fade to nothing.
 * @property dotSizePercent a dot's diameter as a percentage of its cell. Below the ceiling the dots stay separate
 *   points; at it they would touch and read as blocks.
 * @property showSeconds seconds in the same dots, smaller, after the minutes. Off by default: with it off nothing
 *   in the header updates more often than the minute.
 * @property showDate the numeric date in the same dots under the time, in place of the text date line.
 */
@Immutable
data class DotMatrixClockOptions(
    val brightnessPercent: Int = DEFAULT_BRIGHTNESS_PERCENT,
    val dotSizePercent: Int = DEFAULT_DOT_SIZE_PERCENT,
    val showSeconds: Boolean = false,
    val showDate: Boolean = false,
) {
    /** The same options with both percentages inside the range the settings offer. */
    fun normalized(): DotMatrixClockOptions = copy(
        brightnessPercent = brightnessPercent.coerceIn(MIN_BRIGHTNESS_PERCENT, MAX_PERCENT),
        dotSizePercent = dotSizePercent.coerceIn(MIN_DOT_SIZE_PERCENT, MAX_DOT_SIZE_PERCENT),
    )

    companion object {
        const val MIN_BRIGHTNESS_PERCENT = 30
        const val MIN_DOT_SIZE_PERCENT = 40
        const val MAX_DOT_SIZE_PERCENT = 95
        const val MAX_PERCENT = 100
        const val DEFAULT_BRIGHTNESS_PERCENT = 100
        const val DEFAULT_DOT_SIZE_PERCENT = 75
    }
}
