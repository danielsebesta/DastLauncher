package dev.sebesta.dastlauncher.data.apps

/**
 * The intent contract for opening DastLauncher settings from its own app list entry.
 *
 * Settings live in their own activity, with their own task (settings spec rules 69 and 71), so the opener starts
 * that activity instead of launching DastLauncher's entry as a generic app. The module cannot see the app's classes,
 * so the activity is named here; the name is part of the published manifest.
 */
object LauncherSettingsIntent {
    const val SETTINGS_ACTIVITY_CLASS = "dev.sebesta.dastlauncher.SettingsActivity"
}
