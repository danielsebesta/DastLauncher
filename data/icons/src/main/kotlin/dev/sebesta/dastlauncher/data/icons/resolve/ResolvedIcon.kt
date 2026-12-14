package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

/**
 * The icon to draw. The caller loads the named drawable. This type never means "draw nothing".
 */
internal sealed interface ResolvedIcon {
    /**
     * A drawable from a pack, including a calendar day and a per-app pack choice.
     *
     * [themed] is true when the drawable comes from a themed pack and should be tinted.
     */
    data class PackDrawable(
        val packPackage: String,
        val drawableName: String,
        val themed: Boolean = false,
    ) : ResolvedIcon

    /** The picture the person picked for this activity. */
    data object PickedImage : ResolvedIcon

    /**
     * The platform icon's own monochrome layer.
     *
     * Returned only when the caller says that layer exists. No glyph is generated here.
     */
    data object PlatformMonochrome : ResolvedIcon

    /**
     * The calendar drawables the app itself publishes.
     *
     * [drawableName] has no leading zero. It lives in [packageName], not in an icon pack.
     */
    data class AppCalendarDrawable(
        val packageName: String,
        val drawableName: String,
    ) : ResolvedIcon

    /** The icon the app ships. */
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
