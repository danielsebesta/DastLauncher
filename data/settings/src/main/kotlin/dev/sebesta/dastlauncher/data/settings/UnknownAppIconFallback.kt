package dev.sebesta.dastlauncher.data.settings

/** How unknown apps look when the Material Symbols global preset is on and no default glyph matches. */
enum class UnknownAppIconFallback(val storageKey: String) {
    /** Up to two letters from the app's launcher-visible label. */
    Monogram("monogram"),

    /** A thin ring in the glyph tint, with no letters. */
    Ring("ring"),
    ;

    companion object {
        fun fromStorageKey(key: String?): UnknownAppIconFallback =
            entries.firstOrNull { it.storageKey == key } ?: Monogram
    }
}
