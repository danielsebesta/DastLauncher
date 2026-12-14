package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.ui.graphics.Color

/**
 * One option of a [SettingsChoiceDialog], named so that colour or an icon is never the only way to tell them apart.
 *
 * @param swatch a colour drawn beside the name, for a choice that is a colour.
 */
internal class SettingsChoice<out T>(
    val value: T,
    val label: String,
    val swatch: Color? = null,
    val summary: String? = null,
)
