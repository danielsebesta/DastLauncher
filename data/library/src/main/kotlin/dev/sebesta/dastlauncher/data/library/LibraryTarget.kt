package dev.sebesta.dastlauncher.data.library

/** An app entry or a pinned shortcut. Folders, widgets and notification text are not targets. */
sealed interface LibraryTarget {
    data class App(val key: AppKey) : LibraryTarget

    data class Shortcut(val key: ShortcutKey) : LibraryTarget
}
