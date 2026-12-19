package dev.sebesta.dastlauncher.feature.settings.ui

import com.materialkolor.hct.Hct

internal class AccentHct(
    val hue: Double,
    val chroma: Double,
    val tone: Double,
) {
    fun toArgb(): Int = Hct.from(hue, chroma, tone).toInt()

    companion object {
        fun of(argb: Int): AccentHct {
            val hct = Hct.fromInt(argb)
            return AccentHct(hue = hct.hue, chroma = hct.chroma, tone = hct.tone)
        }

        val HUE_RANGE = 0f..360f
        val CHROMA_RANGE = 0f..120f
        val TONE_RANGE = 0f..100f
    }
}
