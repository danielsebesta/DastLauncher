package dev.sebesta.dastlauncher.feature.settings.hiddenapps

internal data class HiddenAppsUiState(
    val isLoaded: Boolean = false,
    val apps: List<HiddenAppItem> = emptyList(),
    val notice: HiddenAppsNotice? = null,
)
