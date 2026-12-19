package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

/**
 * The icon a person picked for one launcher activity, or [Automatic] when nothing is stored.
 *
 * A pack drawable or picked image is used only when [PackDrawable.loads] or [PickedImage.loads] is
 * true. A file that cannot be loaded is kept by the caller and is not a result here.
 *
 * Every stored variant carries the per-icon [IconConversion]: how this one icon is reworked (glyph
 * source, contrast, outline, inversion, glyph size, background tolerance, polarity). A neutral
 * conversion renders exactly as before per-icon settings existed and is not written to storage.
 */
sealed interface PerAppIconChoice {
    /** The per-icon conversion; neutral for the two choices that store nothing of their own. */
    val conversion: IconConversion get() = IconConversion.NEUTRAL

    data object Automatic : PerAppIconChoice

    /** Platform icon, including its monochrome layer when the switch is on. Packs are not consulted. */
    data object AppIcon : PerAppIconChoice

    /**
     * The app's own icon with a per-icon conversion and nothing else changed: packs are skipped, as
     * with [AppIcon], and [conversion] decides whether the result is a derived glyph (and from which
     * source) or the colour icon recoloured. This is what the per-icon settings store when the person
     * never picked a different icon, so resetting the conversion returns to [Automatic] or [AppIcon].
     */
    data class ConvertedAppIcon(
        override val conversion: IconConversion,
    ) : PerAppIconChoice

    data class PackDrawable(
        val packPackage: String,
        val drawableName: String,
        val loads: Boolean,
        val themed: Boolean = false,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice

    data class PickedImage(
        val loads: Boolean,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice

    /** A glyph from the bundled Material Symbols subset ([MaterialSymbolCatalog] in code). */
    data class BundledSymbol(
        val symbolName: String,
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice

    /** One or two letters drawn with the bundled Allo face on the icon plate. */
    data class Monogram(
        val text: String,
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice
}
