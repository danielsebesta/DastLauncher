package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.ui.unit.LayoutDirection

/** The conditions every screen state is recorded in. */
internal enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val reducedMotion: Boolean = false,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),
    ReducedMotion(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, reducedMotion = true),
}
