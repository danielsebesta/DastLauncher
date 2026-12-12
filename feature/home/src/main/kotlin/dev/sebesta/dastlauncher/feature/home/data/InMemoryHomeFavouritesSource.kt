package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps favourites for the life of the process until the favourites storage lands. */
@Singleton
internal class InMemoryHomeFavouritesSource @Inject constructor() : HomeFavouritesSource {
    private val ids = MutableStateFlow<List<AppEntryId>>(emptyList())

    override val favourites: Flow<List<AppEntryId>> = ids

    override suspend fun setFavourite(id: AppEntryId, favourite: Boolean) {
        ids.update { current ->
            val without = current.filterNot { it == id }
            if (favourite) without + id else without
        }
    }
}
