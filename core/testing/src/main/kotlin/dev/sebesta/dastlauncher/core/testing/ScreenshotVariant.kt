package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.unit.LayoutDirection

private const val SEED_COLOUR_ARGB: Long = 0xFFB3261E

enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val pitchBlack: Boolean = false,
    val reducedMotion: Boolean = false,
    val seedColorArgb: Long? = null,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),
    ReducedMotion(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, reducedMotion = true),
    PureBlack(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, pitchBlack = true),
    LowContrast(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    DarkFontScale200(darkTheme = true, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    SeedColour(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        seedColorArgb = SEED_COLOUR_ARGB,
    ),
}
