package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.PopupContentBlock
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The writes home makes to the library: favourites and their order, a hidden level and a name. Each runs in the
 * ViewModel's scope, so it finishes even when the sheet that asked for it is gone.
 */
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

    /** The "Popup content" page's write: the whole hidden set replaces the stored override (parity P9). */
    fun setPopupContent(app: AppEntry, hidden: Set<PopupContentBlock>) {
        scope.launch { source.setPopupContent(app, hidden) }
    }

    /** The sheet stays open, so the new name shows at once: the index carries it from the store. */
    fun rename(app: AppEntry, label: String) {
        scope.launch { source.rename(app, label) }
    }

    fun move(moved: FavouriteItem, anchor: FavouriteItem) {
        scope.launch { source.moveFavourite(moved, anchor) }
    }
}
