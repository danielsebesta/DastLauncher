package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.data.library.AppKey
import kotlinx.coroutines.flow.Flow

/**
 * The suggestions the user dismissed from the end of the favourites block (parity H5). Only the library identity of
 * the app is stored, in the same key the launch history uses; what an entry is called, and whether it still exists,
 * is the app index's to say. A dismissal is permanent: there is no undo, only turning suggestions off entirely.
 */
internal interface SuggestionDismissalSource {
    val dismissed: Flow<Set<AppKey>>

    suspend fun dismiss(key: AppKey)
}
