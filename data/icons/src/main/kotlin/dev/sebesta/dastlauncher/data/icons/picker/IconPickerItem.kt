package dev.sebesta.dastlauncher.data.icons.picker

import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole

/**
 * One source tab of the unified icon picker. The picker shows one tab at a time and searches inside it;
 * recents and favourites are sections above the grid, not tabs, so they never hide a source.
 */
sealed interface IconPickerTab {
    /** The bundled Material Symbols subset. */
    data object Symbols : IconPickerTab

    /** One installed icon pack, by package. A picker with three packs has three pack tabs. */
    data class Pack(val packPackage: String, val label: String, val themed: Boolean) : IconPickerTab

    /** Pictures the person picked earlier, plus the action that picks a new one. */
    data object CustomImages : IconPickerTab

    /** One or two letters on the themed plate. */
    data object Monogram : IconPickerTab
}

/**
 * One tappable entry of the picker: a lightweight descriptor, never a bitmap. The grid composes only the
 * visible cells and loads each preview on demand (a bundled glyph by codepoint, a pack drawable by name,
 * a picked file by its stored name), so opening the picker loads no glyphs up front and a pack with
 * thousands of drawables costs one descriptor each.
 *
 * [key] is the stable identity used for recents, favourites, lazy-grid item keys and TalkBack state; it
 * survives relabelling and localisation because it is built from ids, not display text. [label] is the
 * localised name the screen shows and TalkBack reads. [searchTerms] are the extra words search matches:
 * synonyms, the upstream glyph name, pack drawable name parts, category words.
 */
sealed interface IconPickerItem {
    val key: String
    val label: String
    val searchTerms: List<String>
    val tab: IconPickerTab

    /** The choice storing this item makes, with [conversion] carried over from the per-icon settings. */
    fun toChoice(conversion: IconConversion = IconConversion.NEUTRAL): PerAppIconChoice

    /** Back to whatever the launcher would choose on its own. Pinned above the tabs, not in a grid. */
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

    /** The app's own icon, packs skipped. Pinned above the tabs, not in a grid. */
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

    /**
     * A picture the person picked. [storedName] is the file name inside the launcher's own picked-image
     * store, never a content URI: the picker lists what is already copied in, and picking a new picture
     * copies it in first. The label is the name the person saw when picking, kept for search and TalkBack.
     */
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
