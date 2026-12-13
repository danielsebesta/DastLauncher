package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.LibraryStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * The favourites picker of the first run (onboarding spec rule 7): the app index on the left, the user's ticks on the
 * right, and one write to the favourites store when they are done.
 *
 * The tick order is the order home shows, so ticking "Maps" before "Phone" puts Maps above Phone. The list itself
 * never reorders, so a tick never moves the row out from under the finger. The suggestions lead as their own
 * section above the lettered all-apps list and start ticked; unticking one leaves it in place, unticked.
 */
@HiltViewModel
internal class FavouritePickerViewModel @Inject internal constructor(
    private val appIndex: AppIndexRepository,
    private val library: LibraryStore,
    private val defaultAppPackages: DefaultAppPackages,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val ticks = MutableStateFlow<List<AppEntryId>>(emptyList())
    private val suggestions = MutableStateFlow<List<AppEntryId>>(emptyList())
    private val leaving = MutableStateFlow(Leaving())
    private var suggested = false

    val uiState: StateFlow<FavouritePickerState> = combine(
        appIndex.index,
        query,
        ticks,
        leaving,
        suggestions,
    ) { index, query, ticks, leaving, suggestions ->
        stateOf(index, query, ticks, leaving, suggestions)
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber),
            initialValue = FavouritePickerState(),
        )

    init {
        // Rule 7's suggestion: only once, and only from the first snapshot, so unticking everything stays unticked
        // when a package is installed behind the picker's back.
        viewModelScope.launch {
            val index = appIndex.index.first { it.status == AppIndexStatus.Ready }
            if (!suggested) {
                suggested = true
                val picked = FavouriteSuggestions.of(index.pickableApps(), defaultAppPackages.packages())
                suggestions.value = picked
                ticks.value = picked
            }
        }
    }

    fun onEvent(event: FavouritePickerEvent) {
        when (event) {
            is FavouritePickerEvent.QueryChanged -> query.value = event.query
            is FavouritePickerEvent.Toggled -> toggle(event.id)
            FavouritePickerEvent.Confirmed -> save()
            FavouritePickerEvent.DoneHandled -> leaving.update { it.copy(isDone = false) }
            FavouritePickerEvent.CancelRequested -> leaving.update { it.copy(isCancelled = true) }
            FavouritePickerEvent.CancelHandled -> leaving.update { it.copy(isCancelled = false) }
        }
    }

    private fun toggle(id: AppEntryId) {
        ticks.update { current -> if (id in current) current - id else current + id }
    }

    private fun save() {
        viewModelScope.launch {
            val index = appIndex.index.value
            ticks.value.forEach { id -> index.find(id)?.toLibraryTarget()?.let { library.addFavourite(it) } }
            leaving.update { it.copy(isDone = true) }
        }
    }

    private fun stateOf(
        index: AppIndex,
        query: String,
        ticks: List<AppEntryId>,
        leaving: Leaving,
        suggestedIds: List<AppEntryId>,
    ): FavouritePickerState {
        val picked = ticks.toSet()
        val needle = query.trim()
        val byId = index.pickableApps().associateBy { it.id }
        return FavouritePickerState(
            // The suggestions section leads the list and is not narrowed by the search: it is the short way
            // in, and the lettered list below is where a search looks.
            suggestions = if (needle.isEmpty()) {
                suggestedIds.mapNotNull { id ->
                    byId[id]?.let { entry -> FavouritePickerRow(entry.id, entry.label, entry.id in picked) }
                }
            } else {
                emptyList()
            },
            sections = index.sections.mapNotNull { section ->
                val rows = section.entries
                    .filter { !it.isSuspended && !it.isArchived }
                    .filter { it.label.contains(needle, ignoreCase = true) }
                    .map { entry -> FavouritePickerRow(entry.id, entry.label, entry.id in picked) }
                if (rows.isEmpty()) null else FavouritePickerSection(section.label, rows)
            },
            query = query,
            selectedCount = ticks.size,
            isLoading = index.status == AppIndexStatus.Loading,
            isDone = leaving.isDone,
            isCancelled = leaving.isCancelled,
        )
    }

    /** How the picker leaves the screen, told apart from what it shows. */
    private data class Leaving(val isDone: Boolean = false, val isCancelled: Boolean = false)
}
