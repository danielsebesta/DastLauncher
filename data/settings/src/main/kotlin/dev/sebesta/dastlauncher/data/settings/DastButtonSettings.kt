package dev.sebesta.dastlauncher.data.settings

data class DastButtonSettings(
    val enabled: Boolean = true,
    val tap: DastButtonAction = DastButtonAction.Search,
    val swipeUp: DastButtonAction = DastButtonAction.Camera,
    val useLogo: Boolean = false,
)
