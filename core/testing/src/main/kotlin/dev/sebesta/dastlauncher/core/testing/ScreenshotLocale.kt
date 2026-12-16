package dev.sebesta.dastlauncher.core.testing

import androidx.compose.ui.unit.LayoutDirection

/**
 * A language a scene is recorded in, with the app's real translations: German for long compound words that must wrap
 * or ellipsize, Arabic for a right-to-left layout with its own script and digits, each at 100 % and 200 % font scale.
 *
 * A test applies [qualifiers] before it sets its content (Robolectric's `RuntimeEnvironment.setQualifiers` with a
 * leading `+`, so the test class's screen size stays) and provides [layoutDirection] to the composition.
 */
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
