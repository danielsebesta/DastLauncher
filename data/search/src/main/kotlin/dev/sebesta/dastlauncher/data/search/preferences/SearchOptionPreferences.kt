package dev.sebesta.dastlauncher.data.search.preferences

import kotlinx.coroutines.flow.StateFlow

/**
 * The search options the field menu and the contacts card share (spec section 4).
 *
 * The keys are the backup names `search_contacts`, `search_calculator` and `search_suggestions`, kept in the existing
 * search settings file. Web engine and swipe-up stay in their own stores.
 */
interface SearchOptionPreferences {
    /** Contacts are searched. Off hides the permission card and reads nothing (rule 68). */
    val contacts: StateFlow<Boolean>

    /** The calculator answers. The unit converter is a separate option and stays on. */
    val calculator: StateFlow<Boolean>

    /** Suggested apps fill an empty field (rule 8). */
    val emptyFieldSuggestions: StateFlow<Boolean>

    suspend fun setContacts(enabled: Boolean)

    suspend fun setCalculator(enabled: Boolean)

    suspend fun setEmptyFieldSuggestions(enabled: Boolean)
}
