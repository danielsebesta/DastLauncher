package dev.sebesta.dastlauncher.data.icons.conversion

import android.content.pm.ApplicationInfo
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCategoryDefaults

sealed interface CategoryFallbackGlyph {
    data class Symbol(val symbolName: String, val category: Int) : CategoryFallbackGlyph

    data object NeutralRing : CategoryFallbackGlyph

    companion object {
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
