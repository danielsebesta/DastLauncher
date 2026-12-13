package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.unit.LayoutDirection

/**
 * The conditions a scene is recorded in, shared by every module's screenshot tests.
 *
 * This is the superset of the variants modules recorded before the harness was shared: each module selects the
 * subset it records in its parameter list. [LowContrast] is the one variant with no condition of its own beyond
 * light, LTR and 1x: the wallpaper it stands for is each module's fixture, so modules map it (and [Dark]) to
 * their dark and busy stand-in wallpapers.
 */
enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val pitchBlack: Boolean = false,
    val reducedMotion: Boolean = false,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),
    ReducedMotion(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, reducedMotion = true),
    PureBlack(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, pitchBlack = true),
    LowContrast(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
}
