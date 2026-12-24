package dev.sebesta.dastlauncher.feature.home.returning

import dev.sebesta.dastlauncher.core.ui.launch.IconPlace

internal enum class ReturnLayer(val place: IconPlace, val isKept: Boolean) {
    Home(IconPlace.Home, isKept = false),
    ScrolledHome(IconPlace.Home, isKept = true),
    AppList(IconPlace.AppList, isKept = true),
    Folder(IconPlace.Folder, isKept = true),
}
