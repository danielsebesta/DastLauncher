package dev.sebesta.dastlauncher.feature.search.model

import dev.sebesta.dastlauncher.data.search.ContactsPermission
import dev.sebesta.dastlauncher.data.search.SearchSource

internal enum class SearchBanner(val source: SearchSource, val action: Action) {
    Shortcuts(SearchSource.Shortcuts, Action.SetAsHomeApp),
    Contacts(SearchSource.Contacts, Action.Allow),
    Calendar(SearchSource.Calendar, Action.Allow),
    Files(SearchSource.Files, Action.Allow),
    ;

    val permission: String?
        get() = when (this) {
            Contacts -> ContactsPermission.PERMISSION
            Shortcuts, Calendar, Files -> null
        }

    enum class Action {
        Allow,

        SetAsHomeApp,
    }
}
