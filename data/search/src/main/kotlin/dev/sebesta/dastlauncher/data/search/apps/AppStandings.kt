package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.launchHistoryKey
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.FolderMember
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

internal data class AppStandings(
    private val launchScores: Map<AppKey, Double> = emptyMap(),
    private val favourites: Set<AppKey> = emptySet(),
) {
    fun launchScoreOf(app: AppEntry): Double =
        launchHistoryKey(app.id, app.profileKind)?.let(launchScores::get) ?: 0.0

    fun isFavourite(app: AppEntry): Boolean = launchHistoryKey(app.id, app.profileKind) in favourites

    override fun toString(): String = "AppStandings(launched=${launchScores.size}, favourites=${favourites.size})"
}

internal fun appStandings(
    history: Flow<List<LaunchHistoryEntry>>,
    favourites: Flow<List<FavouriteItem>>,
    folders: Flow<List<Folder>>,
): Flow<AppStandings> = combine(history, favourites, folders) { launched, items, stored ->
    val onHome = items.filterIsInstance<FavouriteItem.App>().map { it.key }
    val inFolders = stored.flatMap { it.members }.filterIsInstance<FolderMember.App>().map { it.key }
    AppStandings(
        launchScores = launched.associate { it.key to it.score },
        favourites = (onHome + inFolders).toSet(),
    )
}.distinctUntilChanged()
