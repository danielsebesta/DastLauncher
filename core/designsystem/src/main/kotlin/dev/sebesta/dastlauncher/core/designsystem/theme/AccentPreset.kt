package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.materialkolor.hct.Hct

private const val CHROMA = 48.0
private const val TONE = 50.0

/**
 * The preset accents (customisation spec rule 12): eight hues at one chroma and one tone, so they sit at one visual
 * weight. The name is what a setting stores and what a swatch is called, so colour is never the only identifier.
 */
enum class AccentPreset(private val hue: Double) {
    Blue(hue = 265.0),
    Teal(hue = 195.0),
    Green(hue = 145.0),
    Amber(hue = 85.0),
    Orange(hue = 50.0),
    Red(hue = 27.0),
    Rose(hue = 350.0),
    Violet(hue = 300.0),
    ;

    val seed: Color = Color(Hct.from(hue, CHROMA, TONE).toInt())

    companion object {
        /** The preset called [name], or null when this version does not know it. */
        fun named(name: String): AccentPreset? = entries.firstOrNull { it.name == name }
    }
}
