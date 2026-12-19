package dev.sebesta.dastlauncher.data.settings

sealed interface AccentSource {
    data object Wallpaper : AccentSource

    data class Preset(val name: String) : AccentSource

    data class Custom(val argb: Int) : AccentSource
}
