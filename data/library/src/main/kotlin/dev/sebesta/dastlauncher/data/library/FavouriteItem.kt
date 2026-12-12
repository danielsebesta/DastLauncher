package dev.sebesta.dastlauncher.data.library

/** One favourites row, in the user's order. The first item is the top row. */
sealed interface FavouriteItem {
    data class App(val key: AppKey) : FavouriteItem

    data class Shortcut(val key: ShortcutKey) : FavouriteItem

    data class Folder(val id: Long) : FavouriteItem
}
