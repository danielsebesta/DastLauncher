package dev.sebesta.dastlauncher.data.settings

data class IconTweaks(
    val deriveGlyph: Boolean = false,
    val contrastPercent: Int = 0,
    val invert: Boolean = false,
) {
    val isNeutral: Boolean get() = !deriveGlyph && contrastPercent == 0 && !invert

    companion object {
        const val MAX_CONTRAST_PERCENT = 100
        const val CONTRAST_STEP_PERCENT = 10
    }
}
