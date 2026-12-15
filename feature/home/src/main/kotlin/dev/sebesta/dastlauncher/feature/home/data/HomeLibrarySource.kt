package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.PopupContentOverride
import kotlinx.coroutines.flow.Flow
import dev.sebesta.dastlauncher.data.library.PopupContentBlock as StoredPopupContentBlock

/**
 * What home keeps about its rows: the favourites and their order, an entry's name and how much of it shows.
 * `:data:library` persists them, so they survive a restart. A Private Space entry is refused, because nothing about it
 * may be written.
 */
interface HomeLibrarySource {
    /** Every favourite row, from the top of the block to the bottom. Folders and shortcuts are not home rows yet. */
    val favourites: Flow<List<FavouriteItem>>

    /** Appends the app to the end of the block. False when it is already there, or when the write is refused. */
    suspend fun addFavourite(app: AppEntry): Boolean

    suspend fun removeFavourite(app: AppEntry): Boolean

    /** Moves the row at [fromIndex] to [toIndex], counted over the whole favourites list. */
    suspend fun moveFavourite(fromIndex: Int, toIndex: Int): Boolean

    /** Sets the level. [HiddenLevel.Shown] clears it; favourites and folders keep the app either way. */
    suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean

    /** The blocks each app's Row popup hides. Apps without a row show every block. */
    val popupContent: Flow<List<PopupContentOverride>>

    /** Sets the blocks [app]'s Row popup hides. An empty set restores the default. */
    suspend fun setPopupContent(app: AppEntry, hidden: Set<StoredPopupContentBlock>): Boolean

    /** Sets the custom label. Blank text returns the app to its system label. */
    suspend fun rename(app: AppEntry, label: String): Boolean

    /** Pins [shortcutId] of [app] as a favourite row (app-popup rule 14). False for private entries. */
    suspend fun addShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    /** Unpins [shortcutId] of [app] from favourites and every folder (app-popup rule 14). */
    suspend fun removeShortcutFavourite(app: AppEntry, shortcutId: String): Boolean

    /**
     * The shortcut ids of [app]'s package and profile pinned in favourites or a folder — the complete set the
     * platform's pinned report replaces, never a delta (app-popup rule 51).
     */
    suspend fun pinnedShortcutIds(app: AppEntry): Set<String>
}
