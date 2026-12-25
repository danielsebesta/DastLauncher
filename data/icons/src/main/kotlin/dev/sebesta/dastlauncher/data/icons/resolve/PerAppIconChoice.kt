package dev.sebesta.dastlauncher.data.icons.resolve

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

sealed interface PerAppIconChoice {
    val conversion: IconConversion get() = IconConversion.NEUTRAL

    data object Automatic : PerAppIconChoice

    data object AppIcon : PerAppIconChoice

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

    data class BundledSymbol(
        val symbolName: String,
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice

    data class Monogram(
        val text: String,
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
        override val conversion: IconConversion = IconConversion.NEUTRAL,
    ) : PerAppIconChoice
}

fun IconConversion.toPerAppIconChoice(): PerAppIconChoice =
    if (isNeutral) PerAppIconChoice.Automatic else PerAppIconChoice.ConvertedAppIcon(coerced())
