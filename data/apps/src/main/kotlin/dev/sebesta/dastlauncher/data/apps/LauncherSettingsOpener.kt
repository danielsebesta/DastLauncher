package dev.sebesta.dastlauncher.data.apps

/** Opens DastLauncher settings, for a launch of the launcher's own app list entry. */
internal interface LauncherSettingsOpener {
    /** False when settings cannot be opened now. */
    fun open(): Boolean
}
