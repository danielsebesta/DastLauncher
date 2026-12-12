package dev.sebesta.dastlauncher.data.library

/** An app or a pinned shortcut inside a folder. A folder never contains a folder or a widget. */
sealed interface FolderMember {
    data class App(val key: AppKey) : FolderMember

    data class Shortcut(val key: ShortcutKey) : FolderMember
}
