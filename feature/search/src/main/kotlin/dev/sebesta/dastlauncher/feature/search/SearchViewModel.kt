package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.search.CommandResult
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEngine
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.PrivateSpaceSearchEntry
import dev.sebesta.dastlauncher.data.search.apps.activeModeForSearch
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.data.AppActivitySource
import dev.sebesta.dastlauncher.feature.search.data.AppSettingsOpener
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.data.SearchBannerSource
import dev.sebesta.dastlauncher.feature.search.data.StoreSearch
import dev.sebesta.dastlauncher.feature.search.model.FieldTextRequest
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

@HiltViewModel
class SearchViewModel @Inject internal constructor(
    private val engine: SearchEngine,
    private val appIndex: AppIndexRepository,
    private val usage: UsageStore,
    private val opener: SearchOpener,
    private val bannerSource: SearchBannerSource,
    private val storeSearch: StoreSearch,
    private val memory: SearchTextMemory,
    private val menu: SearchMenuHost,
    private val privateSpaceOpener: PrivateSpaceSearchOpener,
    private val appSettingsOpener: AppSettingsOpener,
    private val savedState: SavedStateHandle,
    internal val contactPhotoLoader: ContactPhotoLoader = ContactPhotoLoader.NoOp,
    private val modesStore: ModesStore = IdleModesStore,
    private val modesOverride: ModesOverrideStore = IdleModesOverrideStore,
    private val doNotDisturb: DoNotDisturbSource = DoNotDisturbSource.AlwaysOff,
    private val focusMode: ActiveFocusMode? = null,
    activitySource: AppActivitySource = AppActivitySource.None,
) : ViewModel() {
    private val local = MutableStateFlow(
        LocalState(
            text = "",
            editedSinceOpened = savedState[KEY_EDITED] ?: false,
            store = storeSearch.find(),
        ),
    )
    private val response = MutableStateFlow<SearchResponse?>(null)

    private val mappers = MapperCache()

    private val commandRequests = MutableSharedFlow<SearchCommand>(extraBufferCapacity = 1)
    internal val confirmedCommands: SharedFlow<SearchCommand> = commandRequests
    private val emptySearchApps = EmptySearchApps(usage)
    private val activity = HeldAppActivity(activitySource)

    private val activeMode = MutableStateFlow<LauncherMode?>(null)
    private val isOpen = MutableStateFlow(false)
    private var enterPending = false

    private var autoLaunch = false
    private var previousText = ""
    private var typed = false
    private var composing = false
    private var autoLaunchedFor: String? = null
    private var openedResult = false

    private val menuState = menu.state(viewModelScope)

    private val actor = SearchActor(
        opener = opener,
        privateSpaceOpener = privateSpaceOpener,
        usage = usage,
        scope = viewModelScope,
        onOpened = { openedResult = true },
        onMessage = { message -> if (message != null) local.update { it.copy(message = message) } },
    )

    private val handOff = SearchWebGate(
        menu = menu,
        acknowledgedIds = { menuState.value.acknowledgedEngineIds },
        scope = viewModelScope,
        onPrompt = { note -> local.update { it.copy(privacyNote = note) } },
        send = { chip -> actor.onActed(SearchEvent.ChipClicked(chip)) },
    )

    internal val uiState: StateFlow<SearchUiState> = combine(
        local,
        response,
        appIndex.index,
        bannerSource.banners,
        combine(menuState, activeMode, activity.current, ::Conditions),
    ) { local, response, index, banners, conditions -> build(local, response, index, banners, conditions) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber), SearchUiState())

    init {
        viewModelScope.launch {
            val mode = focusMode?.mode ?: activeModeForSearch(
                modesStore.modes,
                modesOverride.manualModeId,
                doNotDisturb.doNotDisturbOn,
            )
            mode.collect { activeMode.value = it }
        }
        viewModelScope.launch { menu.preferences.autoLaunch.collect { autoLaunch = it } }
        viewModelScope.launch { isOpen.collectLatest { open -> if (open) engine.warmUp() } }
        viewModelScope.launch { activity.followWhileClosed(isOpen) }
        viewModelScope.launch {
            engine.search(local.map { it.searchKey }.distinctUntilChanged().map { it.first }).collect {
                response.value = it
                actOnEnterIfDecided()
                launchIfUnambiguous(it)
            }
        }
    }

    internal fun onEvent(event: SearchEvent) {
        if (onBannerEvent(event) || handOff.onEvent(event) || onCommandEvent(event)) return
        when (event) {
            is SearchEvent.Opened -> open(event.initialText)

            is SearchEvent.TextChanged -> changeText(event.text, event.composing)

            SearchEvent.EnterPressed -> if (local.value.text.isNotBlank()) {
                enterPending = true
                actOnEnterIfDecided()
            }

            SearchEvent.CloseRequested, SearchEvent.Left -> close(requestClose = event == SearchEvent.CloseRequested)

            SearchEvent.CloseHandled -> local.update { it.copy(closeRequested = false) }

            is SearchEvent.FilterSelected -> {
                enterPending = false
                local.update { it.copy(selectedFilter = event.source) }
            }

            SearchEvent.MessageShown -> local.update { it.copy(message = null) }

            is SearchEvent.Acted -> actor.onActed(event)

            else -> Unit
        }
    }

    private fun onCommandEvent(event: SearchEvent): Boolean = when (event) {
        is SearchEvent.CommandClicked -> {
            local.update { it.copy(pendingCommand = event.command) }
            true
        }

        is SearchEvent.CommandConfirmed -> {
            local.update { it.copy(pendingCommand = null) }
            viewModelScope.launch { commandRequests.emit(event.command) }
            close(discardText = true)
            true
        }

        SearchEvent.CommandCancelled -> {
            local.update { it.copy(pendingCommand = null) }
            true
        }

        else -> false
    }

    private fun onBannerEvent(event: SearchEvent): Boolean = when (event) {
        is SearchEvent.BannerConfirmed -> {
            confirm(event.banner)
            true
        }

        is SearchEvent.BannerDismissed -> {
            viewModelScope.launch { bannerSource.dismiss(event.banner) }
            true
        }

        SearchEvent.PermissionAnswered -> {
            local.update { it.copy(permissionToAsk = null) }
            bannerSource.refresh()
            true
        }

        SearchEvent.PermissionBlocked -> {
            local.update { it.copy(permissionToAsk = null, permissionBlocked = true) }
            bannerSource.refresh()
            true
        }

        SearchEvent.Resumed -> {
            bannerSource.refresh()
            local.update { it.copy(store = storeSearch.find()) }
            true
        }

        else -> false
    }

    private suspend fun build(
        local: LocalState,
        response: SearchResponse?,
        index: AppIndex,
        banners: List<SearchBanner>,
        conditions: Conditions,
    ): SearchUiState {
        val options = conditions.options
        val answered = response?.takeIf { it.text.isNotBlank() }
        val isWaitingForTheFirstAnswer = answered == null && index.status != AppIndexStatus.Loading
        if (local.text.isBlank() || isWaitingForTheFirstAnswer) {
            val idle = if (options.suggestions) {
                emptySearchApps.from(index, conditions.mode, conditions.activity)
            } else {
                SearchBody.Idle()
            }
            return SearchUiState(
                text = local.text,
                body = idle,
                message = local.message,
                fieldText = local.fieldText,
                permissionToAsk = local.permissionToAsk,
                permissionBlocked = local.permissionBlocked,
                opening = local.opening,
                closeRequested = local.closeRequested,
                menu = options,
                privacyNote = local.privacyNote,
                pendingCommand = local.pendingCommand,
            )
        }
        val mapped = mappers.of(index).map(answered, banners, local.selectedFilter)
        return SearchUiState(
            text = local.text,
            body = mapped.body,
            chips = mapped.chips,
            bestMatchKey = mapped.bestMatchKey,
            filters = mapped.filters,
            store = local.store.takeIf { local.selectedFilter == null },
            selectedFilter = local.selectedFilter,
            message = local.message,
            fieldText = local.fieldText,
            permissionToAsk = local.permissionToAsk,
            permissionBlocked = local.permissionBlocked,
            opening = local.opening,
            closeRequested = local.closeRequested,
            menu = options,
            privacyNote = local.privacyNote,
            pendingCommand = local.pendingCommand,
        )
    }

    private fun open(initialText: String) {
        isOpen.value = true
        previousText = ""
        typed = false
        composing = false
        autoLaunchedFor = null
        if (local.value.editedSinceOpened) return
        val restored = if (initialText.isEmpty()) memory.restore() else ""
        val text = initialText.ifEmpty { restored }
        if (text.isEmpty()) {
            if (local.value.text.isNotEmpty() || local.value.fieldText != null) {
                local.update { it.copy(text = "", fieldText = FieldTextRequest(""), selectedFilter = null) }
            }
            return
        }
        savedState[KEY_EDITED] = true
        local.update {
            it.copy(
                text = text,
                editedSinceOpened = true,
                selectedFilter = it.selectedFilter.takeIf { restored.isNotEmpty() },
                openings = it.openings + 1,
                fieldText = FieldTextRequest(text, selectAll = restored.isNotEmpty()),
                pendingCommand = null,
            )
        }
    }

    private fun changeText(text: String, composing: Boolean) {
        enterPending = false
        this.composing = composing
        if (text != local.value.text) {
            previousText = local.value.text
            typed = true
            savedState[KEY_EDITED] = true
        }
        local.update {
            it.copy(
                text = text,
                editedSinceOpened = it.editedSinceOpened || text != it.text,
                selectedFilter = if (text.isBlank()) null else it.selectedFilter,
            )
        }
    }

    private fun actOnEnterIfDecided() {
        val current = response.value ?: return
        if (!enterPending || current.text != local.value.text || !current.isBestMatchFinal) return
        val selected = local.value.selectedFilter
        val best = mappers.of(appIndex.index.value).bestMatchFor(current, selected)
        if (selected != null && best == null && !current.isComplete) return
        enterPending = false
        if (best == null) return
        val text = current.text.trim()
        if (best is CommandResult) {
            local.update { it.copy(pendingCommand = best.command) }
        } else if (best is WebResult) {
            handOff.openResult(best.engine.id, text, best.url) { actor.openBest(best, text) }
        } else {
            actor.openBest(best, text)
        }
    }

    private fun launchIfUnambiguous(current: SearchResponse) {
        if (!autoLaunch || !typed || current.text != local.value.text) return
        if (local.value.selectedFilter?.let { it != SearchSource.Apps } == true) return
        if (autoLaunchedFor == current.text) return
        val apps = current.blocks.firstOrNull { it.source == SearchSource.Apps }?.results.orEmpty()
        val candidates = apps.filterIsInstance<EntryResult>().filter { !PrivateSpaceSearchEntry.isSynthetic(it.id) }
        val app = AutoLaunch.appToLaunch(previousText, current.text, candidates, composing)
            ?: return
        autoLaunchedFor = current.text
        local.update { it.copy(opening = app.entry.title) }
        actor.openBest(app, current.text)
    }

    private fun confirm(banner: SearchBanner) {
        val permission = banner.permission
        if (permission != null && local.value.permissionBlocked) {
            if (!appSettingsOpener.open()) local.update { it.copy(message = SearchMessage.NothingCanOpen) }
            return
        }
        bannerSource.confirm(banner)
        permission?.let { value -> local.update { state -> state.copy(permissionToAsk = value) } }
    }

    internal fun leaveAfterOpening(): Boolean {
        if (!openedResult) return false
        openedResult = false
        close(discardText = true, requestClose = false, force = true)
        return true
    }

    private fun close(discardText: Boolean = false, requestClose: Boolean = true, force: Boolean = false) {
        isOpen.value = false
        if (!requestClose && !force && !local.value.editedSinceOpened) return
        enterPending = false
        val text = if (discardText) "" else local.value.text
        memory.remember(text)
        response.value = null
        savedState[KEY_EDITED] = false
        local.update {
            it.copy(
                text = text,
                editedSinceOpened = false,
                selectedFilter = it.selectedFilter.takeIf { text.isNotBlank() },
                closeRequested = requestClose,
                fieldText = null,
                privacyNote = null,
                pendingCommand = null,
            )
        }
    }

    private class MapperCache {
        private var index: AppIndex? = null
        private var mapper: SearchResponseMapper? = null

        fun of(index: AppIndex): SearchResponseMapper {
            val cached = mapper
            if (cached != null && this.index === index) return cached
            return SearchResponseMapper(index).also {
                this.index = index
                mapper = it
            }
        }
    }

    private companion object {
        const val KEY_EDITED = "searchTextEdited"
    }

    private class Conditions(val options: SearchMenuState, val mode: LauncherMode?, val activity: AppActivity?)

    private data class LocalState(
        val text: String = "",
        val editedSinceOpened: Boolean = false,
        val selectedFilter: SearchSource? = null,
        val message: SearchMessage? = null,
        val permissionToAsk: String? = null,
        val permissionBlocked: Boolean = false,
        val store: StoreApp? = null,
        val closeRequested: Boolean = false,
        val fieldText: FieldTextRequest? = null,
        val opening: String? = null,
        val privacyNote: WebPrivacyPrompt? = null,
        val pendingCommand: SearchCommand? = null,
        val openings: Int = 0,
    ) {
        val searchKey: Pair<String, Int> get() = text to openings
    }
}

private object IdleModesStore : ModesStore {
    override val modes = flowOf(emptyList<LauncherMode>())

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next
}

private object IdleModesOverrideStore : ModesOverrideStore {
    override val manualModeId = flowOf<String?>(null)

    override suspend fun setManualModeId(modeId: String?) = Unit
}
