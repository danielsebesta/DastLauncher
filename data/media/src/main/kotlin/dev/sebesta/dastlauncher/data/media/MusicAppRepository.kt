package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.AppEntry
import kotlinx.coroutines.flow.StateFlow

interface MusicAppRepository {
    val markedPackages: StateFlow<Set<String>>

    val connection: StateFlow<HeadphoneConnection?>

    val suggestion: StateFlow<MusicAppSuggestion?>

    suspend fun awaitLoaded() = Unit

    suspend fun setMarked(entry: AppEntry, marked: Boolean)

    fun dismissSuggestion()
}
