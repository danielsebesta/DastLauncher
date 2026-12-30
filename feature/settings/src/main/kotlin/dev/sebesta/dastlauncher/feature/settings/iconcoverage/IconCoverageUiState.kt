package dev.sebesta.dastlauncher.feature.settings.iconcoverage

internal data class IconCoverageUiState(
    val isLoaded: Boolean = false,
    val indexUnavailable: Boolean = false,
    val hasUsablePack: Boolean = false,
    val apps: List<UncoveredApp> = emptyList(),
    val notice: IconCoverageNotice? = null,
    val picker: IconReplacementPickerState? = null,
)
