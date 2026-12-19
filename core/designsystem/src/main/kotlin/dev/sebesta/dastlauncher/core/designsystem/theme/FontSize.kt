package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

enum class FontSize(val key: String, internal val scale: Float) {
    Small("small", scale = 0.875f),
    Default("default", scale = 1f),
    Large("large", scale = 1.125f),
    Larger("larger", scale = 1.25f),
    ;

    companion object {
        fun fromKey(key: String?): FontSize = entries.firstOrNull { it.key == key } ?: Default
    }
}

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
