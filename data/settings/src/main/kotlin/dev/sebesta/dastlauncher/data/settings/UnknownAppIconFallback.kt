package dev.sebesta.dastlauncher.data.settings

/** What an app gets when the Material Symbols global preset is on and no default glyph matches it. */
enum class UnknownAppIconFallback(val storageKey: String) {
    /** The app's own system icon, as it looks without the preset. */
    AppIcon("app_icon"),

    /** Up to two letters from the app's launcher-visible label. */
    Monogram("monogram"),

    /** A thin ring in the glyph tint, with no letters. */
    Ring("ring"),
    ;

    companion object {
        val Default: UnknownAppIconFallback = AppIcon

        /** An absent or unreadable key reads as [Default], so a newer or damaged file never breaks the setting. */
        fun fromStorageKey(key: String?): UnknownAppIconFallback =
            entries.firstOrNull { it.storageKey == key } ?: Default
    }
}
