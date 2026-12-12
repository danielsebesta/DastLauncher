package dev.sebesta.dastlauncher.data.search

/**
 * Starts the app shortcut behind a shortcut row. The id is that row's [SearchEntry.id], so the screen hands back what
 * the provider gave it and never parses a shortcut itself.
 */
interface ShortcutLauncher {
    /** False when the shortcut is gone, its app is gone, or DastLauncher no longer holds the home role. */
    fun start(id: String): Boolean
}
