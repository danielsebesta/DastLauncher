package dev.sebesta.dastlauncher.core.designsystem.wallpaper

private val CHANNEL_RANGE = 0..255

internal data class SrgbColor(
    val red: Int,
    val green: Int,
    val blue: Int,
) {
    init {
        require(red in CHANNEL_RANGE && green in CHANNEL_RANGE && blue in CHANNEL_RANGE) {
            "sRGB channels are 8-bit values in 0..255"
        }
    }
}
