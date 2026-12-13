package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntryId

/** What the favourites picker asks for (onboarding spec rule 7). */
internal sealed interface FavouritePickerEvent {
    /** The search field's text changed; the list narrows to labels containing it. */
    data class QueryChanged(val query: String) : FavouritePickerEvent

    /** A row was tapped: tick it, or untick it. The order of the ticks is the order they are saved in. */
    data class Toggled(val id: AppEntryId) : FavouritePickerEvent

    /** "Done": write the ticked apps to the favourites store, then leave for home. */
    data object Confirmed : FavouritePickerEvent

    /** The route left for home after the save. */
    data object DoneHandled : FavouritePickerEvent

    /** Back, or "Back": return to the Ready screen without writing anything. */
    data object CancelRequested : FavouritePickerEvent

    /** The route left for the Ready screen. */
    data object CancelHandled : FavouritePickerEvent
}
