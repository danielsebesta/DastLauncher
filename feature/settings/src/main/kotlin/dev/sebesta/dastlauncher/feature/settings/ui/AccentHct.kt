package dev.sebesta.dastlauncher.feature.settings.ui

import com.materialkolor.hct.Hct

/**
 * The hue, chroma and tone of a colour in the HCT space the custom accent sliders move through (customisation spec
 * rule 13). The solver inside [Hct.from] brings an out-of-gamut request back into sRGB, so any slider position
 * still yields a displayable colour.
 */
internal class AccentHct(
    val hue: Double,
    val chroma: Double,
    val tone: Double,
) {
    /** The opaque ARGB int of this colour. */
    fun toArgb(): Int = Hct.from(hue, chroma, tone).toInt()

    companion object {
        /** The HCT coordinates of the opaque colour [argb] names. */
        fun of(argb: Int): AccentHct {
            val hct = Hct.fromInt(argb)
            return AccentHct(hue = hct.hue, chroma = hct.chroma, tone = hct.tone)
        }

        /** Slider ranges for the picker's three sliders, as material3's Slider sees them. */
        val HUE_RANGE = 0f..360f
        val CHROMA_RANGE = 0f..120f
        val TONE_RANGE = 0f..100f
    }
}
