package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import kotlinx.coroutines.flow.Flow

/**
 * The extension point for sources that need the user's say before they answer: contacts, calendar and files ask for a
 * permission, shortcuts need the home role. A source's provider and its banner come together in the PR that adds it.
 */
internal interface SearchBannerSource {
    /** The cards to show now; a card disappears once its source is granted or turned off. */
    val banners: Flow<List<SearchBanner>>

    /** "Allow" or "Set as home app". */
    fun confirm(banner: SearchBanner)

    /** "Turn off": the source stops being searched and its card does not return (acceptance 12). */
    suspend fun dismiss(banner: SearchBanner)

    /** Reads the sources' state again: after the system's answer, and whenever the screen comes back to the front. */
    fun refresh()
}
