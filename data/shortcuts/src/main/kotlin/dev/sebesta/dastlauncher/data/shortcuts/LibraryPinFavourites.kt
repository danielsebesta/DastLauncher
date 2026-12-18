package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class LibraryPinFavourites @Inject constructor(
    private val store: LibraryStore,
) : PinFavourites {
    override suspend fun isPinned(request: PinRequest): Boolean {
        val key = request.shortcutKey() ?: return false
        val inFavourites = store.favourites.first().any { it is FavouriteItem.Shortcut && it.key == key }
        return inFavourites || store.folders.first().any { folder ->
            folder.members.any { it is FolderMember.Shortcut && it.key == key }
        }
    }

    // An accepted external pin is listed in the alphabetical list and starts as a favourite (rule 28). A listed
    // shortcut the user took out of favourites is not "already pinned" above, so pinning it again restores the row.
    override suspend fun add(request: PinRequest): Boolean =
        request.shortcutKey()?.let { store.addListedShortcutFavourite(it) } ?: false
}

/** Null for a widget and for Private Space, so no write for them ever reaches the store. */
private fun PinRequest.shortcutKey(): ShortcutKey? {
    if (kind != PinRequestKind.Shortcut) return null
    val profile = when (profileKind) {
        PinProfileKind.Personal -> ProfileKind.Personal
        PinProfileKind.Work -> ProfileKind.Work
        PinProfileKind.Private -> return null
    }
    return ShortcutKey(packageName = packageName, shortcutId = itemId, profile = profile)
}
