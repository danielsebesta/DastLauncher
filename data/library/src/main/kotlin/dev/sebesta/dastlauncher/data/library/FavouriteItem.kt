package dev.sebesta.dastlauncher.data.library

sealed interface FavouriteItem {
    data class App(val key: AppKey) : FavouriteItem

    data class Shortcut(val key: ShortcutKey) : FavouriteItem

    data class Folder(val id: Long) : FavouriteItem
}
