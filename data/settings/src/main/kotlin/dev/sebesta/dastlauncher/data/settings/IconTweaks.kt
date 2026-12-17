package dev.sebesta.dastlauncher.data.settings

/**
 * How the launcher reworks the icons it draws, on top of the pack and the themed switch.
 *
 * @param deriveGlyph true gives apps without a monochrome layer a tinted glyph cut out of their colour icon, so the
 *   themed look covers every app.
 * @param contrastPercent how far colours are pushed apart, 0 for the icon as drawn up to [MAX_CONTRAST_PERCENT]. A
 *   derived glyph also gets crisper edges as it grows.
 * @param invert true swaps light and dark in colour icons.
 */
data class IconTweaks(
    val deriveGlyph: Boolean = false,
    val contrastPercent: Int = 0,
    val invert: Boolean = false,
) {
    /** True when icons are drawn exactly as their source made them. */
    val isNeutral: Boolean get() = !deriveGlyph && contrastPercent == 0 && !invert

    companion object {
        const val MAX_CONTRAST_PERCENT = 100
        const val CONTRAST_STEP_PERCENT = 10
    }
}
