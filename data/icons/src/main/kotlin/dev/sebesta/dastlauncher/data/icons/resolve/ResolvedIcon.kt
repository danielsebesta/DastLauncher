package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

internal sealed interface ResolvedIcon {
    data class PackDrawable(
        val packPackage: String,
        val drawableName: String,
        val themed: Boolean = false,
    ) : ResolvedIcon

    data object PickedImage : ResolvedIcon

    data object PlatformMonochrome : ResolvedIcon

    data class AppCalendarDrawable(
        val packageName: String,
        val drawableName: String,
    ) : ResolvedIcon

    data object PlatformIcon : ResolvedIcon

    data class BundledSymbol(
        val symbolName: String,
        val codepoint: Int,
        val tintRole: IconGlyphTintRole,
    ) : ResolvedIcon

    data class BundledMonogram(
        val text: String,
        val tintRole: IconGlyphTintRole,
        val ring: Boolean = false,
    ) : ResolvedIcon
}
