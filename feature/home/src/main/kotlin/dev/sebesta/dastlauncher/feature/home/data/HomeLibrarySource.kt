package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import kotlinx.coroutines.flow.Flow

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

    /** Sets the custom label. Blank text returns the app to its system label. */
    suspend fun rename(app: AppEntry, label: String): Boolean
}
