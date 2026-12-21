package dev.sebesta.dastlauncher.feature.home.returning

internal enum class LaunchSurface(val keepsPlace: Boolean) {
    AppList(keepsPlace = true),
    Folder(keepsPlace = true),
    Home(keepsPlace = false),
    Search(keepsPlace = false),
}
