package dev.sebesta.dastlauncher.data.search.preferences

import kotlinx.coroutines.flow.StateFlow

/**
 * The search settings that outlive a search (spec section 4). The text typed into search is never here: the only
 * trace of a search is the usage record of what was opened.
 */
interface SearchPreferences {
    /** "Launch when only one app matches", off until the user turns it on (rule 40). */
    val autoLaunch: StateFlow<Boolean>

    suspend fun setAutoLaunch(enabled: Boolean)
}
