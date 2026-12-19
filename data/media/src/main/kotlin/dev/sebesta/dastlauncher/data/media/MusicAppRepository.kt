package dev.sebesta.dastlauncher.data.media

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

interface MusicAppRepository {
    val markedPackages: StateFlow<Set<String>>

    val connection: StateFlow<HeadphoneConnection?>

    val suggestion: StateFlow<MusicAppSuggestion?>

    suspend fun setMarked(entry: AppEntry, marked: Boolean)

    suspend fun toggleMarked(entry: AppEntry): Boolean

    fun isMarked(id: AppEntryId): Boolean

    fun dismissSuggestion()
}
