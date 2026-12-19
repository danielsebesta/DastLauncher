package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

@Immutable
data class DotMatrixClockOptions(
    val brightnessPercent: Int = DEFAULT_BRIGHTNESS_PERCENT,
    val dotSizePercent: Int = DEFAULT_DOT_SIZE_PERCENT,
    val showSeconds: Boolean = false,
    val showDate: Boolean = false,
) {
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
