package dev.sebesta.dastlauncher.feature.search.data

/** Opens DastLauncher settings from a search row; false when settings cannot be opened now. */
internal interface LauncherSettingsOpener {
    fun open(): Boolean
}
