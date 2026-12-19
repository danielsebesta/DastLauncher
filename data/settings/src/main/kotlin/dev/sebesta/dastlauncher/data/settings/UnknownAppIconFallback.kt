package dev.sebesta.dastlauncher.data.settings

enum class UnknownAppIconFallback(val storageKey: String) {
    AppIcon("app_icon"),

    Monogram("monogram"),

    Ring("ring"),
    ;

    companion object {
        val Default: UnknownAppIconFallback = AppIcon

        fun fromStorageKey(key: String?): UnknownAppIconFallback =
            entries.firstOrNull { it.storageKey == key } ?: Default
    }
}
