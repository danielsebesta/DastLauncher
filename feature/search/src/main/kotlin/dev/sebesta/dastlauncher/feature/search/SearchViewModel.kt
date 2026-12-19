package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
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
    /** The user's modes, so mode-hidden apps stay out of the suggestions; idle in tests that do not exercise modes. */
    private val modesStore: ModesStore = IdleModesStore,
    /** The manual mode pin; null is Automatic (D10). */
    private val modesOverride: ModesOverrideStore = IdleModesOverrideStore,
) : ViewModel() {
    private val local = MutableStateFlow(
        LocalState(
            // Rule 66: the typed text itself is never put in saved state, which the system may
            // persist; only the edited flag survives process death, and the field reopens empty.
            text = "",
            editedSinceOpened = savedState[KEY_EDITED] ?: false,
            store = storeSearch.find(),
        ),
    )
    private val response = MutableStateFlow<SearchResponse?>(null)

    /** The mapper for the current index, kept so its app map is not rebuilt on every emission. */
    private val mappers = MapperCache()

    /** Slash commands the user confirmed; the host runs each one (parity S12). */
    private val commandRequests = MutableSharedFlow<SearchCommand>(extraBufferCapacity = 1)
    internal val confirmedCommands: SharedFlow<SearchCommand> = commandRequests
    private val suggestedApps = SuggestedApps(usage)

    /**
     * The mode whose hidden apps search must not show, for the empty-query
     * suggestions; typed results are filtered in the data layer. Resolved
     * from the stores like the providers (manual pin, then schedule), so an
     * NFC-activated mode and a boundary crossed while search is open are
     * not seen here either — see activeModeForSearch.
     */
    private val activeMode = MutableStateFlow<LauncherMode?>(null)
    private var enterPending = false

    /** Whether the setting is on, and what the last edit did (rules 40 and 65). */
    private var autoLaunch = false
    private var previousText = ""
    private var typed = false
    private var composing = false
    private var autoLaunchedFor: String? = null

    private val menuState = menu.state(viewModelScope)

    private val actor = SearchActor(
        opener = opener,
        privateSpaceOpener = privateSpaceOpener,
        usage = usage,
        scope = viewModelScope,
        onOpened = { close(discardText = true) },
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
        menuState,
    ) { local, response, index, banners, options -> build(local, response, index, banners, options) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber), SearchUiState())

    init {
        viewModelScope.launch {
            activeModeForSearch(modesStore.modes, modesOverride.manualModeId).collect {
                activeMode.value = it
            }
        }
        viewModelScope.launch { menu.preferences.autoLaunch.collect { autoLaunch = it } }
        viewModelScope.launch {
            // The engine cancels the previous run whenever the text changes, so a late answer never reaches `response`.
            engine.search(local.map { it.text }.distinctUntilChanged()).collect {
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
            SearchEvent.EnterPressed -> pressEnter()
            SearchEvent.CloseRequested, SearchEvent.Left -> close(requestClose = event == SearchEvent.CloseRequested)
            SearchEvent.CloseHandled -> local.update { it.copy(closeRequested = false) }
            is SearchEvent.FilterSelected -> local.update { it.copy(selectedFilter = event.source) }
            SearchEvent.MessageShown -> local.update { it.copy(message = null) }
            is SearchEvent.Acted -> actor.onActed(event)
            else -> Unit
        }
    }

    /** Slash commands ask before they run: a tap or Enter only raises the dialog (parity S12). */
    private fun onCommandEvent(event: SearchEvent): Boolean = when (event) {
        is SearchEvent.CommandClicked -> {
            local.update { it.copy(pendingCommand = event.command) }
            true
        }

        is SearchEvent.CommandConfirmed -> {
            // The dialog's Run: the command goes to the host and search closes like it did for an opened result.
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

    /** Banner cards, their buttons and the permission answers belong to the banner source (section 3). */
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
        options: SearchMenuState,
    ): SearchUiState {
        if (local.text.isBlank()) {
            val suggestions = if (options.suggestions) suggestedApps.from(index, activeMode.value) else emptyList()
            return SearchUiState(
                text = local.text,
                body = SearchBody.Idle(suggestions),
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
        // A response for an older text is never shown under the new one: its rows and chips would
        // still open (or send) the previous query. The new run's first answer replaces it.
        val current = response?.takeIf { it.text == local.text }
        val mapped = mappers.of(index).map(current, banners, local.selectedFilter)
        return SearchUiState(
            text = local.text,
            body = mapped.body,
            chips = mapped.chips,
            bestMatchKey = mapped.bestMatchKey,
            filters = mapped.filters,
            store = local.store,
            selectedFilter = local.selectedFilter?.takeIf { it in mapped.filters },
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

    /**
     * Rules 1 and 5: a key's character wins over the text of the last search, which only comes back for thirty
     * seconds.
     *
     * A text the user typed is never replaced by the text this event carries: the screen re-sends the text it opened
     * with after a rotation, a window resize or any recomposition of the route, and the edits have to survive that.
     * [LocalState.editedSinceOpened] remembers that, and closing search clears it so rule 5 applies again.
     */
    private fun open(initialText: String) {
        previousText = ""
        typed = false
        composing = false
        autoLaunchedFor = null
        if (local.value.editedSinceOpened) return
        val restored = if (initialText.isEmpty()) memory.restore() else ""
        val text = initialText.ifEmpty { restored }
        if (text.isEmpty()) {
            // The text of the last search is older than thirty seconds or was discarded: the field opens empty.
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
                // The text typed here outranks the text the screen opened with, however often it re-sends it.
                editedSinceOpened = it.editedSinceOpened || text != it.text,
                selectedFilter = if (text.isBlank()) null else it.selectedFilter,
            )
        }
    }

    private fun pressEnter() {
        if (local.value.text.isBlank()) return
        enterPending = true
        actOnEnterIfDecided()
    }

    /** Enter pressed while the best match is still undecided acts once, when the decision is made (rule 30). */
    private fun actOnEnterIfDecided() {
        val current = response.value ?: return
        if (!enterPending || current.text != local.value.text || !current.isBestMatchFinal) return
        enterPending = false
        val best = current.bestMatch ?: return
        val text = current.text.trim()
        if (best is CommandResult) {
            local.update { it.copy(pendingCommand = best.command) }
        } else if (best is WebResult) {
            handOff.openResult(best.engine.id, text, best.url) { actor.openBest(best, text) }
        } else {
            actor.openBest(best, text)
        }
    }

    /**
     * Rule 40: with auto-launch on, a text that only one app matches strongly opens that app without Enter. It fires
     * at most once per text and never for text search opened with.
     */
    private fun launchIfUnambiguous(current: SearchResponse) {
        if (!autoLaunch || !typed || current.text != local.value.text) return
        if (autoLaunchedFor == current.text) return
        val apps = current.blocks.firstOrNull { it.source == SearchSource.Apps }?.results.orEmpty()
        // The synthetic Private Space row is no app: it opens only on a deliberate tap or Enter (rule 55).
        val candidates = apps.filterIsInstance<EntryResult>().filter { !PrivateSpaceSearchEntry.isSynthetic(it.id) }
        val app = AutoLaunch.appToLaunch(previousText, current.text, candidates, composing)
            ?: return
        autoLaunchedFor = current.text
        local.update { it.copy(opening = app.entry.title) }
        actor.openBest(app, current.text)
    }

    /**
     * A card's Allow needs a runtime permission, which only the screen can ask for (section 3). Once Android stops
     * showing its dialog, the card opens this app's settings page instead, where the permission can still be granted.
     */
    private fun confirm(banner: SearchBanner) {
        val permission = banner.permission
        if (permission != null && local.value.permissionBlocked) {
            if (!appSettingsOpener.open()) local.update { it.copy(message = SearchMessage.NothingCanOpen) }
            return
        }
        bannerSource.confirm(banner)
        permission?.let { value -> local.update { state -> state.copy(permissionToAsk = value) } }
    }

    /**
     * Rule 5: closing keeps the text for thirty seconds, unless a result opened, which discards it. The kept text
     * lives in [memory] only; the field's request to show it is dropped, so a later open shows it only through
     * [open], while the thirty seconds last.
     *
     * @param requestClose false when search has already left the screen, as on the Home button, so there is nothing
     *   left to close and the next open must not close at once. A search left after a close has nothing to keep: its
     *   thirty seconds already run from that close.
     */
    private fun close(discardText: Boolean = false, requestClose: Boolean = true) {
        if (!requestClose && !local.value.editedSinceOpened) return
        enterPending = false
        val text = if (discardText) "" else local.value.text
        memory.remember(text)
        // Rule 5 takes over again: the next open brings the text back selected, so edits no longer outrank it.
        // The old response goes too, so its rows cannot flash on the next open.
        response.value = null
        savedState[KEY_EDITED] = false
        local.update {
            it.copy(
                text = text,
                editedSinceOpened = false,
                closeRequested = requestClose,
                fieldText = null,
                privacyNote = null,
                pendingCommand = null,
            )
        }
    }

    /** Keeps one mapper alive while the index instance is the same one. */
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
    )
}

/** No modes wired (previews and tests that do not exercise modes): automatic, no rows. */
private object IdleModesStore : ModesStore {
    override val modes = flowOf(emptyList<LauncherMode>())

    override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next
}

private object IdleModesOverrideStore : ModesOverrideStore {
    override val manualModeId = flowOf<String?>(null)

    override suspend fun setManualModeId(modeId: String?) = Unit
}
