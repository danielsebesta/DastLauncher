package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import com.materialkolor.hct.Hct

internal val seedColorsAroundTheWheel: List<Pair<String, Color>> = listOf(
    "Blue" to 265.0,
    "Teal" to 195.0,
    "Green" to 145.0,
    "Amber" to 85.0,
    "Orange" to 50.0,
    "Red" to 27.0,
    "Rose" to 350.0,
    "Violet" to 300.0,
).map { (name, hue) -> name to Color(Hct.from(hue, SEED_CHROMA, SEED_TONE).toInt()) }

private const val SEED_CHROMA = 48.0
private const val SEED_TONE = 50.0
