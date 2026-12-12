package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** Favourites a test owns, kept in memory: no database, no app index. */
internal class FakeHomeFavouritesSource(initial: List<AppEntryId> = emptyList()) : HomeFavouritesSource {
    private val ids = MutableStateFlow(initial)

    /** What the store was asked for, in order, so a test can check the writes. */
    val writes = mutableListOf<Pair<AppEntryId, Boolean>>()

    override val favourites: Flow<List<AppEntryId>> = ids

    override suspend fun setFavourite(id: AppEntryId, favourite: Boolean) {
        writes += id to favourite
        ids.update { current ->
            val without = current.filterNot { it == id }
            if (favourite) without + id else without
        }
    }
}
