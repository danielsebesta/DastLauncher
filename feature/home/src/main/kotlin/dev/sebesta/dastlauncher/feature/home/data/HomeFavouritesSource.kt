package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.Flow

/**
 * The user's favourites in their manual order. Only identities are stored: what an entry is called, and whether it
 * still exists, is the app index's to say.
 */
interface HomeFavouritesSource {
    val favourites: Flow<List<AppEntryId>>

    suspend fun setFavourite(id: AppEntryId, favourite: Boolean)
}
