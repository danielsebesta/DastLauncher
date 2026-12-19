package dev.sebesta.dastlauncher.feature.home.applist

internal data class AppListState(val open: Boolean = false, val hasLeftTop: Boolean = false) {
    companion object {
        val Closed = AppListState()
    }
}
