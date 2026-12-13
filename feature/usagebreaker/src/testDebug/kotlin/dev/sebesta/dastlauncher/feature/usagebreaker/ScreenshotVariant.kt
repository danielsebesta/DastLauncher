package dev.sebesta.dastlauncher.feature.usagebreaker

import androidx.compose.ui.unit.LayoutDirection

/** The conditions every component is recorded in. */
internal enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),
}
