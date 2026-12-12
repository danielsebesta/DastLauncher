package dev.sebesta.dastlauncher.data.apps

/**
 * The intent contract for opening DastLauncher settings from its own app list entry.
 *
 * The settings activity (settings spec rules 69 and 71) is the long-term home of settings and does not exist
 * yet, so the opener starts the home activity — the entry point that exists (settings spec rule 1) — with
 * [EXTRA_OPEN_SETTINGS] set instead of launching the launcher activity as a generic app. The settings shell
 * reads the extra when it lands.
 */
object LauncherSettingsIntent {
    const val EXTRA_OPEN_SETTINGS = "dev.sebesta.dastlauncher.extra.OPEN_LAUNCHER_SETTINGS"

    /** The single activity that hosts home and, later, settings. Its name is part of the published manifest. */
    const val HOME_ACTIVITY_CLASS = "dev.sebesta.dastlauncher.HomeActivity"
}
