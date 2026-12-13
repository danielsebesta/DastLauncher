package dev.sebesta.dastlauncher.feature.settings

/** The version name of the installed app, which the About page shows. */
fun interface AppVersionSource {
    fun versionName(): String
}
