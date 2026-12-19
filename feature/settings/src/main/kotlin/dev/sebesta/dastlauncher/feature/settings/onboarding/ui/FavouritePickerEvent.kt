package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntryId

internal sealed interface FavouritePickerEvent {
    data class QueryChanged(val query: String) : FavouritePickerEvent

    data class Toggled(val id: AppEntryId) : FavouritePickerEvent

    data object Confirmed : FavouritePickerEvent

    data object DoneHandled : FavouritePickerEvent

    data object CancelRequested : FavouritePickerEvent

    data object CancelHandled : FavouritePickerEvent
}
