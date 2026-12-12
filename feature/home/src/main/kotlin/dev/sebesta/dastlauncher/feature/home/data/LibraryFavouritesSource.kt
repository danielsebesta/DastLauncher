package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * Favourites as the favourites store keeps them: package, entry point and profile, in the user's order, on disk.
 *
 * The store holds identities that outlive this process; the app index turns each one back into the entry home draws,
 * so an app that was updated or uninstalled is skipped rather than shown as a hole. Private Space apps are never
 * stored, so they are never favourites (app index spec rule 56).
 */
@Singleton
internal class LibraryFavouritesSource @Inject constructor(
    private val store: LibraryStore,
    private val appIndex: AppIndexRepository,
) : HomeFavouritesSource {
    override val favourites: Flow<List<AppEntryId>> = combine(store.favourites, appIndex.index) { items, index ->
        items.filterIsInstance<FavouriteItem.App>().mapNotNull { item -> index.entryFor(item.key)?.id }
    }

    override suspend fun setFavourite(id: AppEntryId, favourite: Boolean) {
        val target = appIndex.index.value.find(id)?.toLibraryTarget() ?: return
        if (favourite) store.addFavourite(target) else store.removeFavourite(target)
    }
}

/**
 * The entry a stored key points at. A package whose entry point was renamed by an update still has exactly one
 * launcher activity, so the package finds it again instead of forgetting the favourite.
 */
private fun AppIndex.entryFor(key: AppKey): AppEntry? {
    val serials = profiles.filter { it.kind.storedKind() == key.profile }.map { it.serial }
    return serials.firstNotNullOfOrNull { serial -> find(AppEntryId(key.packageName, key.activityClass, serial)) }
        ?: serials.firstNotNullOfOrNull { serial -> entriesOf(key.packageName, serial).singleOrNull() }
}

private fun AppEntry.toLibraryTarget(): LibraryTarget.App? = LibraryTarget.App(
    AppKey(
        packageName = id.packageName,
        activityClass = id.activityName,
        profile = profileKind.storedKind() ?: return null,
    ),
)

/** A clone profile is stored as work: the store keeps the two apart only where the system does. */
private fun ProfileKind.storedKind(): StoredProfileKind? = when (this) {
    ProfileKind.Personal -> StoredProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> StoredProfileKind.Work
    ProfileKind.Private -> null
}
