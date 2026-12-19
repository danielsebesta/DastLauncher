package dev.sebesta.dastlauncher.core.designsystem.theme

enum class LauncherFont(val key: String) {
    Allo("bundled"),
    PlusJakartaSans("plus_jakarta_sans"),
    System("system"),
    ;

    companion object {
        fun fromKey(key: String?): LauncherFont = entries.firstOrNull { it.key == key } ?: Allo
    }
}
