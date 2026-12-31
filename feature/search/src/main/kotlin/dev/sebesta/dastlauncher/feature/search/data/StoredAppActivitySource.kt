package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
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
    override fun activity(): Flow<AppActivity> =
        combine(history.ranked(), library.favourites, library.folders) { launched, favourites, folders ->
            AppActivity(
                openedMillis = launched.associate { it.key to it.lastLaunchedMillis },
                favourites = appsOnHome(favourites, folders),
            )
        }
}

internal fun appsOnHome(favourites: List<FavouriteItem>, folders: List<Folder>): Set<AppKey> {
    val rows = favourites.filterIsInstance<FavouriteItem.App>().map { it.key }
    val inFolders = folders.flatMap { it.members }.filterIsInstance<FolderMember.App>().map { it.key }
    return (rows + inFolders).toSet()
}
