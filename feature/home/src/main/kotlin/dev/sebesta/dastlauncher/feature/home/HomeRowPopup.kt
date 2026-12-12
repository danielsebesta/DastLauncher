package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState

/**
 * The Row popup that is open on home: the row it grew out of, and everything the popup draws.
 *
 * @property bounds where the row was, in window pixels, for a launch from the popup's header.
 */
@Immutable
data class HomeRowPopup(
    val app: AppEntry,
    val bounds: SourceBounds,
    val ui: RowPopupUiState,
) {
    override fun toString(): String = "HomeRowPopup(ui=$ui)"
}
