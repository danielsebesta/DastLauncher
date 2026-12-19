package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.SearchLockOut

internal enum class LockOut(val wayOut: SettingId) {
    SearchUnreachable(SettingId.GlanceSearchButton),
    FavouritesBlank(SettingId.ShowLabels),
}

internal fun lockOuts(settings: LockOutSettings): List<LockOut> = buildList {
    val searchReachable = SearchLockOut.isSearchReachable(settings.gestures, settings.glanceSearchButton)
    if (!searchReachable) {
        add(LockOut.SearchUnreachable)
    }
    if (!settings.showIcons && !settings.showLabels) {
        add(LockOut.FavouritesBlank)
    }
}
