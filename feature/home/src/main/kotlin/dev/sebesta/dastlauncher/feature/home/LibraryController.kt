package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class LibraryController(
    private val source: HomeLibrarySource,
    private val scope: CoroutineScope,
) {
    fun addFavourite(app: AppEntry) {
        scope.launch { source.addFavourite(app) }
    }

    fun removeFavourite(app: AppEntry) {
        scope.launch { source.removeFavourite(app) }
    }

    fun hide(app: AppEntry, level: HiddenLevel) {
        scope.launch { source.setHiddenLevel(app, level) }
    }

    fun setPopupContent(app: AppEntry, hidden: Set<PopupContentBlock>) {
        scope.launch { source.setPopupContent(app, hidden) }
    }

    fun rename(app: AppEntry, label: String) {
        scope.launch { source.rename(app, label) }
    }

    fun move(moved: FavouriteItem, anchor: FavouriteItem) {
        scope.launch { source.moveFavourite(moved, anchor) }
    }
}
