package dev.sebesta.dastlauncher.data.icons.picker

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

sealed interface IconPickerItem {
    val key: String
    val label: String
    val searchTerms: List<String>

    fun toChoice(conversion: IconConversion = IconConversion.NEUTRAL): PerAppIconChoice

    data class Automatic(override val label: String) : IconPickerItem {
        override val key: String = "automatic"
        override val searchTerms: List<String> = listOf("automatic", "default", "reset")
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            if (conversion.isNeutral) {
                PerAppIconChoice.Automatic
            } else {
                PerAppIconChoice.ConvertedAppIcon(conversion)
            }
    }

    data class AppIcon(override val label: String) : IconPickerItem {
        override val key: String = "app-icon"
        override val searchTerms: List<String> = listOf("app icon", "original", "platform")
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            if (conversion.isNeutral) {
                PerAppIconChoice.AppIcon
            } else {
                PerAppIconChoice.ConvertedAppIcon(conversion)
            }
    }

    data class Symbol(
        val symbolName: String,
        override val label: String,
        override val searchTerms: List<String> = emptyList(),
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
    ) : IconPickerItem {
        override val key: String = "sym:$symbolName"
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            PerAppIconChoice.BundledSymbol(symbolName, tintRole, conversion)
    }

    data class PackDrawable(
        val packPackage: String,
        val drawableName: String,
        val themed: Boolean,
        override val label: String,
        override val searchTerms: List<String> = emptyList(),
    ) : IconPickerItem {
        override val key: String = "pack:$packPackage/$drawableName"
        override fun toChoice(conversion: IconConversion): PerAppIconChoice = PerAppIconChoice.PackDrawable(
            packPackage = packPackage,
            drawableName = drawableName,
            loads = true,
            themed = themed,
            conversion = conversion,
        )
    }

    data class Monogram(
        val text: String,
        override val label: String,
        override val searchTerms: List<String> = emptyList(),
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
    ) : IconPickerItem {
        override val key: String = "mono:$text"
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            PerAppIconChoice.Monogram(text, tintRole, conversion)
    }
}
