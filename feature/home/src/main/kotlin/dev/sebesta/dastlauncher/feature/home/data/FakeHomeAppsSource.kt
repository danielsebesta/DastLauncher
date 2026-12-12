package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** An in-memory source for previews and tests. */
internal class FakeHomeAppsSource(initial: HomeAppsSnapshot = PreviewData.loaded) : HomeAppsSource {
    val current = MutableStateFlow(initial)
    var refreshCount = 0
        private set

    override val snapshot: Flow<HomeAppsSnapshot> = current

    override suspend fun refresh() {
        refreshCount++
    }

    override suspend fun setFavourite(key: AppKey, favourite: Boolean) {
        current.update { snapshot ->
            if (snapshot !is HomeAppsSnapshot.Loaded) return@update snapshot
            val app = snapshot.sections.flatMap { it.apps }.first { it.key == key }
            val others = snapshot.favourites.filterNot { it.key == key }
            snapshot.copy(favourites = if (favourite) others + app.copy(isFavourite = true) else others)
        }
    }
}
