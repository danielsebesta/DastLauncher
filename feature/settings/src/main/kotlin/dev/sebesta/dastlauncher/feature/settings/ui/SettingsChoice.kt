package dev.sebesta.dastlauncher.feature.settings.ui

internal class SettingsChoice<out T>(
    val value: T,
    val label: String,
    val summary: String? = null,
)
