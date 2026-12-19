package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.unit.LayoutDirection

enum class ScreenshotLocale(
    val qualifiers: String,
    val layoutDirection: LayoutDirection,
    val fontScale: Float,
) {
    German(qualifiers = "de", layoutDirection = LayoutDirection.Ltr, fontScale = 1f),
    GermanFontScale200(qualifiers = "de", layoutDirection = LayoutDirection.Ltr, fontScale = 2f),
    Arabic(qualifiers = "ar-ldrtl", layoutDirection = LayoutDirection.Rtl, fontScale = 1f),
    ArabicFontScale200(qualifiers = "ar-ldrtl", layoutDirection = LayoutDirection.Rtl, fontScale = 2f),
}
