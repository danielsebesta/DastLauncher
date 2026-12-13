package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * The favourites picker's rows and the user's ticks (onboarding spec rule 7: "Pick favourites", a multi-select app
 * list, then home).
 *
 * @property suggestions the first run's suggestions as their own section above the lettered list, in the order
 *   they were suggested. They start ticked and stay in the section while ticked or unticked, so no row moves
 *   under the finger; the same apps also appear in their lettered sections below, with the same tick.
 * @property sections every app that can be picked, grouped in the app index's lettered sections (the index sorts
 *   with the system collation, Czech digraphs included) and narrowed by [query]. The order never changes while
 *   the user ticks, so rows do not move under the finger.
 * @property selectedCount how many apps are ticked; the running count line reads it.
 * @property isLoading the app index has not finished its first snapshot.
 * @property isDone the ticked apps reached the favourites store: the route leaves for home.
 * @property isCancelled the user went back to the Ready screen without saving.
 */
@Immutable
internal data class FavouritePickerState(
    val suggestions: List<FavouritePickerRow> = emptyList(),
    val sections: List<FavouritePickerSection> = emptyList(),
    val query: String = "",
    val selectedCount: Int = 0,
    val isLoading: Boolean = true,
    val isDone: Boolean = false,
    val isCancelled: Boolean = false,
) {
    /** Every row of the lettered all-apps list, in display order. */
    val rows: List<FavouritePickerRow> get() = sections.flatMap { it.rows }
}

/** One lettered section of the picker, in the app index's order. */
@Immutable
internal data class FavouritePickerSection(
    val label: String,
    val rows: List<FavouritePickerRow>,
)

/** One pickable app. [isSelected] is the user's tick; a suggestion starts ticked. */
@Immutable
internal data class FavouritePickerRow(
    val id: AppEntryId,
    val label: String,
    val isSelected: Boolean,
)
