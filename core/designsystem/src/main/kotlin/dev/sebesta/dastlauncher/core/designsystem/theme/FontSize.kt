package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

/**
 * The launcher's own text size (parity C7): a discrete step that multiplies every style of the type scale. It is
 * not the system font scale, which Compose already honours on top of this.
 *
 * @property key the stable name the setting and the backup store. It never changes once released.
 * @property scale the multiplier applied to every [TextStyle.fontSize] of the type scale.
 */
enum class FontSize(val key: String, internal val scale: Float) {
    Small("small", scale = 0.875f),
    Default("default", scale = 1f),
    Large("large", scale = 1.125f),
    Larger("larger", scale = 1.25f),
    ;

    companion object {
        /** The size stored under [key]; [Default] when nothing is stored or the key is not one this version knows. */
        fun fromKey(key: String?): FontSize = entries.firstOrNull { it.key == key } ?: Default
    }
}

/**
 * Every style at [scale] times its size and line height, so a larger step never makes the glyphs taller than their
 * line; weights, families and the rest of each style are untouched.
 */
internal fun Typography.scaled(scale: Float): Typography {
    if (scale == 1f) return this
    fun TextStyle.at(factor: Float) = copy(
        fontSize = fontSize * factor,
        lineHeight = if (lineHeight.isSp) lineHeight * factor else lineHeight,
    )
    return copy(
        displayLarge = displayLarge.at(scale),
        displayMedium = displayMedium.at(scale),
        displaySmall = displaySmall.at(scale),
        displayLargeEmphasized = displayLargeEmphasized.at(scale),
        displayMediumEmphasized = displayMediumEmphasized.at(scale),
        displaySmallEmphasized = displaySmallEmphasized.at(scale),
        headlineLarge = headlineLarge.at(scale),
        headlineMedium = headlineMedium.at(scale),
        headlineSmall = headlineSmall.at(scale),
        headlineLargeEmphasized = headlineLargeEmphasized.at(scale),
        headlineMediumEmphasized = headlineMediumEmphasized.at(scale),
        headlineSmallEmphasized = headlineSmallEmphasized.at(scale),
        titleLarge = titleLarge.at(scale),
        titleMedium = titleMedium.at(scale),
        titleSmall = titleSmall.at(scale),
        titleLargeEmphasized = titleLargeEmphasized.at(scale),
        titleMediumEmphasized = titleMediumEmphasized.at(scale),
        titleSmallEmphasized = titleSmallEmphasized.at(scale),
        bodyLarge = bodyLarge.at(scale),
        bodyMedium = bodyMedium.at(scale),
        bodySmall = bodySmall.at(scale),
        bodyLargeEmphasized = bodyLargeEmphasized.at(scale),
        bodyMediumEmphasized = bodyMediumEmphasized.at(scale),
        bodySmallEmphasized = bodySmallEmphasized.at(scale),
        labelLarge = labelLarge.at(scale),
        labelMedium = labelMedium.at(scale),
        labelSmall = labelSmall.at(scale),
        labelLargeEmphasized = labelLargeEmphasized.at(scale),
        labelMediumEmphasized = labelMediumEmphasized.at(scale),
        labelSmallEmphasized = labelSmallEmphasized.at(scale),
    )
}
