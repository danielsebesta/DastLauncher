package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.feature.search.AppActivity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

internal class StoredAppActivitySource @Inject constructor(
    private val history: LaunchHistory,
    private val library: LibraryStore,
) : AppActivitySource {
    override fun activity(): Flow<AppActivity> = combine(history.ranked(), library.favourites) { launched, favourites ->
        AppActivity(
            openedMillis = launched.associate { it.key to it.lastLaunchedMillis },
            favourites = favourites.filterIsInstance<FavouriteItem.App>().mapTo(HashSet()) { it.key },
        )
    }
}
