package dev.sebesta.dastlauncher.core.contrast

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

fun relativeLuminance(color: SrgbColor): Double {
    val red = linearize(color.red)
    val green = linearize(color.green)
    val blue = linearize(color.blue)
    return LUMA_RED * red + LUMA_GREEN * green + LUMA_BLUE * blue
}

fun contrastRatio(first: SrgbColor, second: SrgbColor): Double {
    val lighter = maxOf(relativeLuminance(first), relativeLuminance(second))
    val darker = minOf(relativeLuminance(first), relativeLuminance(second))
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
