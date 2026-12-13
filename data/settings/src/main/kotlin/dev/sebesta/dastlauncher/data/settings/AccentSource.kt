package dev.sebesta.dastlauncher.data.settings

/** Where the accent colour comes from (customisation spec rule 10). No screen knows which one is active. */
sealed interface AccentSource {
    /** The platform's wallpaper colours. */
    data object Wallpaper : AccentSource

    /** One of the named preset swatches, by the name the design system gives it. */
    data class Preset(val name: String) : AccentSource

    /** One opaque colour the user typed, as `0xAARRGGBB`. */
    data class Custom(val argb: Int) : AccentSource
}
