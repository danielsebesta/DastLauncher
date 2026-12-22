package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.usage.ScreenTime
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
private const val MOST_USED_CANDIDATES = 40
private const val TICKS = "ticks"

@HiltViewModel
internal class FavouritePickerViewModel @Inject internal constructor(
    private val appIndex: AppIndexRepository,
    private val library: LibraryStore,
    private val defaultApps: DefaultApps,
    private val screenTime: ScreenTime,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val ticks = MutableStateFlow(savedTicks().orEmpty())
    private val suggestions = MutableStateFlow<List<AppEntryId>?>(null)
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
        viewModelScope.launch {
            appIndex.index.first { it.status == AppIndexStatus.Ready }
            if (!suggested) {
                suggested = true
                val defaults = defaultApps.forEssentials()
                val mostUsed = screenTime.mostUsedPackages(MOST_USED_CANDIDATES) - defaultApps.launchers()
                val taken = library.favourites.first().filterIsInstance<FavouriteItem.App>().map { it.key }.toSet()
                val open = appIndex.index.value.pickableApps().filter { it.libraryKey() !in taken }
                val essentials = FavouriteSuggestions.essentials(open, defaults)
                suggestions.value = FavouriteSuggestions.withMostUsed(essentials, open, mostUsed)
                if (savedTicks() == null) tick(essentials)
            }
        }
    }

    fun onEvent(event: FavouritePickerEvent) {
        when (event) {
            is FavouritePickerEvent.QueryChanged -> query.value = event.query
            is FavouritePickerEvent.Toggled -> toggle(event.id)
            FavouritePickerEvent.Confirmed -> save()
            FavouritePickerEvent.DoneHandled -> leaving.update { it.copy(isDone = false) }
        }
    }

    private fun toggle(id: AppEntryId) {
        tick(if (id in ticks.value) ticks.value - id else ticks.value + id)
    }

    private fun tick(ids: List<AppEntryId>) {
        ticks.value = ids
        savedState[TICKS] = ArrayList(ids.map { "${it.profileSerial}/${it.packageName}/${it.activityName}" })
    }

    private fun savedTicks(): List<AppEntryId>? = savedState.get<ArrayList<String>>(TICKS)?.map { saved ->
        val (serial, packageName, activityName) = saved.split('/', limit = 3)
        AppEntryId(packageName, activityName, serial.toLong())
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
        suggestedIds: List<AppEntryId>?,
    ): FavouritePickerState {
        val picked = ticks.toSet()
        val needle = query.trim()
        val byId = index.pickableApps().associateBy { it.id }
        return FavouritePickerState(
            suggestions = if (needle.isEmpty()) {
                suggestedIds.orEmpty().mapNotNull { id ->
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
            isLoading = index.status == AppIndexStatus.Loading ||
                (index.status == AppIndexStatus.Ready && suggestedIds == null),
            isDone = leaving.isDone,
        )
    }

    private data class Leaving(val isDone: Boolean = false)
}
