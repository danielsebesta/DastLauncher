package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.media.HeadphoneConnection
import dev.sebesta.dastlauncher.data.media.MusicAppRepository
import dev.sebesta.dastlauncher.data.media.MusicAppSuggestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeMusicAppRepository : MusicAppRepository {
    val marked = MutableStateFlow<Set<String>>(emptySet())
    val connectionFlow = MutableStateFlow<HeadphoneConnection?>(null)
    val suggestionFlow = MutableStateFlow<MusicAppSuggestion?>(null)
    val markedWrites = mutableListOf<Pair<AppEntry, Boolean>>()
    var dismissals = 0
        private set

    override val markedPackages: StateFlow<Set<String>> = marked
    override val connection: StateFlow<HeadphoneConnection?> = connectionFlow
    override val suggestion: StateFlow<MusicAppSuggestion?> = suggestionFlow

    override suspend fun setMarked(entry: AppEntry, marked: Boolean) {
        markedWrites += entry to marked
        this.marked.value = if (marked) {
            this.marked.value + entry.id.packageName
        } else {
            this.marked.value - entry.id.packageName
        }
    }

    override fun dismissSuggestion() {
        dismissals++
        suggestionFlow.value = null
    }
}
