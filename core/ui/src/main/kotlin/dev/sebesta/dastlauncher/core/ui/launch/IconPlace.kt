package dev.sebesta.dastlauncher.core.ui.launch

enum class IconPlace(internal val isLandingSpot: Boolean) {
    Home(isLandingSpot = true),
    AppList(isLandingSpot = false),
    Folder(isLandingSpot = false),
    Search(isLandingSpot = false),
    Sheet(isLandingSpot = false),
}
