package dev.sebesta.dastlauncher.core.designsystem.wallpaper

private const val CONTRAST_OFFSET = 0.05

internal fun luminanceContrastRatio(firstLuminance: Double, secondLuminance: Double): Double {
    val lighter = maxOf(firstLuminance, secondLuminance)
    val darker = minOf(firstLuminance, secondLuminance)
    return (lighter + CONTRAST_OFFSET) / (darker + CONTRAST_OFFSET)
}
