package dev.sebesta.dastlauncher.data.search.preferences

import kotlinx.coroutines.flow.StateFlow

interface SearchOptionPreferences {
    val contacts: StateFlow<Boolean>

    val calculator: StateFlow<Boolean>

    val emptyFieldSuggestions: StateFlow<Boolean>

    suspend fun awaitLoaded() = Unit

    suspend fun setContacts(enabled: Boolean)

    suspend fun setCalculator(enabled: Boolean)

    suspend fun setEmptyFieldSuggestions(enabled: Boolean)
}
