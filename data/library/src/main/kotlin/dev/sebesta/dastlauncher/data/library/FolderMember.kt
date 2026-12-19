package dev.sebesta.dastlauncher.data.library

sealed interface FolderMember {
    data class App(val key: AppKey) : FolderMember

    data class Shortcut(val key: ShortcutKey) : FolderMember
}
