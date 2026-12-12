package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.apps.storedLevel
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Home's rows and writes, kept by `:data:library`. */
internal class LibraryHomeSource @Inject constructor(private val store: LibraryStore) : HomeLibrarySource {
    override val favourites: Flow<List<FavouriteItem>> = store.favourites

    override suspend fun addFavourite(app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.addFavourite(it) } ?: false

    override suspend fun removeFavourite(app: AppEntry): Boolean =
        app.libraryTarget()?.let { store.removeFavourite(it) } ?: false

    override suspend fun moveFavourite(fromIndex: Int, toIndex: Int): Boolean =
        store.moveFavourite(fromIndex, toIndex)

    override suspend fun setHiddenLevel(app: AppEntry, level: HiddenLevel): Boolean =
        app.libraryAppKey()?.let { store.setHiddenLevel(it, level.storedLevel()) } ?: false

    override suspend fun rename(app: AppEntry, label: String): Boolean =
        app.libraryTarget()?.let { store.rename(it, label) } ?: false
}

/** Null for a private app, so no write for it ever reaches the store. */
internal fun AppEntry.libraryTarget(): LibraryTarget? = libraryAppKey()?.let(LibraryTarget::App)

private fun AppEntry.libraryAppKey(): AppKey? =
    if (profileKind == ProfileKind.Private) null else libraryKey()
