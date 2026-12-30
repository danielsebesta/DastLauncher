package dev.sebesta.dastlauncher.feature.settings.iconcoverage

internal data class IconReplacementPickerState(
    val app: UncoveredApp,
    val isLoaded: Boolean = false,
    val query: String = "",
    val sections: List<IconReplacementSection> = emptyList(),
)
