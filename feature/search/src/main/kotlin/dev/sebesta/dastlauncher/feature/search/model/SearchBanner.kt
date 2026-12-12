package dev.sebesta.dastlauncher.feature.search.model

import dev.sebesta.dastlauncher.data.search.SearchSource

/** A source that cannot answer until the user acts, and what its card offers (section 3). */
internal enum class SearchBanner(val source: SearchSource, val action: Action) {
    Shortcuts(SearchSource.Shortcuts, Action.SetAsHomeApp),
    Contacts(SearchSource.Contacts, Action.Allow),
    Calendar(SearchSource.Calendar, Action.Allow),
    Files(SearchSource.Files, Action.Allow),
    ;

    enum class Action {
        /** Asks for the runtime permission, or opens the app's system settings page when the system no longer asks. */
        Allow,

        /** Opens the system's home-app choice; shortcuts need the home role. */
        SetAsHomeApp,
    }
}
