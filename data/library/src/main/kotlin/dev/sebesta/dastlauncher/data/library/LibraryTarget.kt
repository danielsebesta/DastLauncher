package dev.sebesta.dastlauncher.data.library

sealed interface LibraryTarget {
    data class App(val key: AppKey) : LibraryTarget

    data class Shortcut(val key: ShortcutKey) : LibraryTarget
}
