package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.ui.graphics.Color

internal class SettingsChoice<out T>(
    val value: T,
    val label: String,
    val swatch: Color? = null,
    val summary: String? = null,
)
