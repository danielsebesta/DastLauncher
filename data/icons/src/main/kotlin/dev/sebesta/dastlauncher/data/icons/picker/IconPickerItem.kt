package dev.sebesta.dastlauncher.data.icons.picker

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

sealed interface IconPickerTab {
    data object Symbols : IconPickerTab

    data class Pack(val packPackage: String, val label: String, val themed: Boolean) : IconPickerTab

    data object CustomImages : IconPickerTab

    data object Monogram : IconPickerTab
}

sealed interface IconPickerItem {
    val key: String
    val label: String
    val searchTerms: List<String>
    val tab: IconPickerTab

    fun toChoice(conversion: IconConversion = IconConversion.NEUTRAL): PerAppIconChoice

    data class Automatic(override val label: String) : IconPickerItem {
        override val key: String = "automatic"
        override val searchTerms: List<String> = listOf("automatic", "default", "reset")
        override val tab: IconPickerTab = IconPickerTab.Symbols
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
        override val tab: IconPickerTab = IconPickerTab.Symbols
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
        override val tab: IconPickerTab = IconPickerTab.Symbols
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
        override val tab: IconPickerTab = IconPickerTab.Pack(packPackage, label = packPackage, themed = themed)
        override fun toChoice(conversion: IconConversion): PerAppIconChoice = PerAppIconChoice.PackDrawable(
            packPackage = packPackage,
            drawableName = drawableName,
            loads = true,
            themed = themed,
            conversion = conversion,
        )
    }

    data class CustomImage(
        val storedName: String,
        override val label: String,
        override val searchTerms: List<String> = emptyList(),
    ) : IconPickerItem {
        override val key: String = "image:$storedName"
        override val tab: IconPickerTab = IconPickerTab.CustomImages
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            PerAppIconChoice.PickedImage(loads = true, conversion = conversion)
    }

    data class Monogram(
        val text: String,
        override val label: String,
        override val searchTerms: List<String> = emptyList(),
        val tintRole: IconGlyphTintRole = IconGlyphTintRole.Primary,
    ) : IconPickerItem {
        override val key: String = "mono:$text"
        override val tab: IconPickerTab = IconPickerTab.Monogram
        override fun toChoice(conversion: IconConversion): PerAppIconChoice =
            PerAppIconChoice.Monogram(text, tintRole, conversion)
    }
}
