package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import kotlin.math.pow

private const val SRGB_ENCODING_CUTOFF = 0.04045
private const val SRGB_LINEAR_SLOPE = 12.92
private const val SRGB_OFFSET = 0.055
private const val SRGB_DIVISOR = 1.055
private const val SRGB_GAMMA = 2.4

private const val LUMA_RED = 0.2126
private const val LUMA_GREEN = 0.7152
private const val LUMA_BLUE = 0.0722

private const val CONTRAST_OFFSET = 0.05

internal fun relativeLuminance(color: SrgbColor): Double {
    val red = linearize(color.red)
    val green = linearize(color.green)
    val blue = linearize(color.blue)
    return LUMA_RED * red + LUMA_GREEN * green + LUMA_BLUE * blue
}

internal fun contrastRatio(first: SrgbColor, second: SrgbColor): Double =
    luminanceContrastRatio(relativeLuminance(first), relativeLuminance(second))

/** WCAG contrast ratio between two relative luminances. */
internal fun luminanceContrastRatio(firstLuminance: Double, secondLuminance: Double): Double {
    val lighter = maxOf(firstLuminance, secondLuminance)
    val darker = minOf(firstLuminance, secondLuminance)
    return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET)
}

private fun linearize(channel: Int): Double {
    val encoded = channel / 255.0
    // WCAG 2.x uses the sRGB encoding cutoff, not the inverse of the 2.4 gamma curve.
    return if (encoded <= SRGB_ENCODING_CUTOFF) {
        encoded / SRGB_LINEAR_SLOPE
    } else {
        ((encoded + SRGB_OFFSET) / SRGB_DIVISOR).pow(SRGB_GAMMA)
    }
}
