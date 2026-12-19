package dev.sebesta.dastlauncher.data.icons.conversion

import android.content.pm.ApplicationInfo
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCategoryDefaults

/**
 * The glyph an app gets when it has no usable icon of its own: extraction produced nothing readable, the
 * platform returned no icon, or a pack drawable failed to load and nothing else is left.
 *
 * The glyph comes from the app's [ApplicationInfo.category] in the same bundled Material Symbols style,
 * on the same plate and at the same optical size as every other themed glyph, so a fallback never looks
 * like a different kind of icon. Category coverage depends on the app's developer declaring one, so this
 * is a fallback, never a promise: an undefined or unknown category gets the neutral ring, the same mark
 * the unknown-app fallback already draws, rather than a guessed symbol.
 *
 * A per-icon choice always wins over this; the conversion settings name this source so a person can see
 * the glyph came from the category and replace it.
 */
sealed interface CategoryFallbackGlyph {
    /** A bundled symbol, by catalog name. The name is always in [MaterialSymbolCatalog]. */
    data class Symbol(val symbolName: String, val category: Int) : CategoryFallbackGlyph

    /** No category to go on: the neutral ring on the themed plate. */
    data object NeutralRing : CategoryFallbackGlyph

    companion object {
        /**
         * The fallback for [category] (an [ApplicationInfo] category constant, or null/undefined when the
         * app declares none). [intentSymbol] and [packageName] refine it exactly as the Material Symbols
         * default does, so the fallback and the default never disagree about an app.
         */
        fun forCategory(
            category: Int?,
            intentSymbol: String? = null,
            packageName: String = "",
        ): CategoryFallbackGlyph {
            val symbol = MaterialSymbolCategoryDefaults.symbolFor(category, intentSymbol, packageName)
                ?: categorySymbol(category)
            return if (symbol != null && MaterialSymbolCatalog.contains(symbol)) {
                Symbol(symbol, category ?: ApplicationInfo.CATEGORY_UNDEFINED)
            } else {
                NeutralRing
            }
        }

        // The same table as MaterialSymbolCategoryDefaults, without its keep-own-icon list: that list
        // protects a good icon from being replaced, and here there is no usable icon left to protect.
        private fun categorySymbol(category: Int?): String? = when (category) {
            ApplicationInfo.CATEGORY_GAME -> "sports_esports"
            ApplicationInfo.CATEGORY_AUDIO -> "music_note"
            ApplicationInfo.CATEGORY_VIDEO -> "movie"
            ApplicationInfo.CATEGORY_IMAGE -> "photo_library"
            ApplicationInfo.CATEGORY_SOCIAL -> "chat"
            ApplicationInfo.CATEGORY_NEWS -> "newspaper"
            ApplicationInfo.CATEGORY_MAPS -> "map"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "checklist"
            ApplicationInfo.CATEGORY_ACCESSIBILITY -> "shield"
            else -> null
        }
    }
}
