package dev.sebesta.dastlauncher.data.settings

/**
 * A combination that traps the user, with the setting an import turns back on.
 * The app list is absent: the rail has no off switch.
 */
internal enum class LockOut(val wayOut: SettingId) {
    SearchUnreachable(SettingId.GlanceSearchButton),
    FavouritesBlank(SettingId.ShowLabels),
}

internal fun lockOuts(settings: LockOutSettings): List<LockOut> = buildList {
    val searchReachable = settings.glanceSearchButton || settings.gestures.bindsOpenSearch()
    if (!searchReachable) {
        add(LockOut.SearchUnreachable)
    }
    if (!settings.showIcons && !settings.showLabels) {
        add(LockOut.FavouritesBlank)
    }
}
