package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.search.SearchEngine
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.data.SearchBannerSource
import dev.sebesta.dastlauncher.feature.search.data.StoreSearch
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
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
) : ViewModel() {
    private val local = MutableStateFlow(LocalState(store = storeSearch.find()))
    private val response = MutableStateFlow<SearchResponse?>(null)
    private val suggestedApps = SuggestedApps(usage)
    private var enterPending = false

    internal val uiState: StateFlow<SearchUiState> = combine(
        local,
        response,
        appIndex.index,
        bannerSource.banners,
    ) { local, response, index, banners -> build(local, response, index, banners) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber), SearchUiState())

    init {
        viewModelScope.launch {
            // The engine cancels the previous run whenever the text changes, so a late answer never reaches `response`.
            engine.search(local.map { it.text }.distinctUntilChanged()).collect {
                response.value = it
                actOnEnterIfDecided()
            }
        }
    }

    internal fun onEvent(event: SearchEvent) {
        when (event) {
            is SearchEvent.TextChanged -> changeText(event.text)

            SearchEvent.EnterPressed -> pressEnter()

            SearchEvent.CloseRequested -> close()

            SearchEvent.CloseHandled -> local.update { it.copy(closeRequested = false) }

            is SearchEvent.FilterSelected -> local.update { it.copy(selectedFilter = event.source) }

            is SearchEvent.BannerConfirmed -> confirm(event.banner)

            is SearchEvent.BannerDismissed -> viewModelScope.launch { bannerSource.dismiss(event.banner) }

            SearchEvent.PermissionAnswered -> {
                local.update { it.copy(permissionToAsk = null) }
                bannerSource.refresh()
            }

            SearchEvent.Resumed -> {
                bannerSource.refresh()
                local.update { it.copy(store = storeSearch.find()) }
            }

            SearchEvent.MessageShown -> local.update { it.copy(message = null) }

            is SearchEvent.Acted -> actOnTap(event)
        }
    }

    private suspend fun build(
        local: LocalState,
        response: SearchResponse?,
        index: AppIndex,
        banners: List<SearchBanner>,
    ): SearchUiState {
        if (local.text.isBlank()) {
            return SearchUiState(
                text = local.text,
                body = SearchBody.Idle(suggestedApps.from(index)),
                message = local.message,
                permissionToAsk = local.permissionToAsk,
                closeRequested = local.closeRequested,
            )
        }
        val mapped = SearchResponseMapper(index).map(response, banners, local.selectedFilter)
        return SearchUiState(
            text = local.text,
            body = mapped.body,
            chips = mapped.chips,
            bestMatchKey = mapped.bestMatchKey,
            filters = mapped.filters,
            store = local.store,
            selectedFilter = local.selectedFilter?.takeIf { it in mapped.filters },
            message = local.message,
            permissionToAsk = local.permissionToAsk,
            closeRequested = local.closeRequested,
        )
    }

    private fun changeText(text: String) {
        enterPending = false
        local.update { it.copy(text = text, selectedFilter = if (text.isBlank()) null else it.selectedFilter) }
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
        current.bestMatch?.let { best -> act(opener.open(best, local.value.text.trim())) }
    }

    private fun actOnTap(event: SearchEvent.Acted) {
        val outcome = when (event) {
            is SearchEvent.AppClicked -> opener.openApp(event.app.appId, event.app.label)
            is SearchEvent.ContactClicked -> opener.openContact(event.contact.lookupUri, event.contact.usageKey)
            is SearchEvent.ShortcutClicked -> opener.openShortcut(event.shortcut.shortcutId, event.shortcut.usageKey)
            is SearchEvent.ChipClicked -> opener.run(event.chip)
            is SearchEvent.ResultCopied -> opener.copy(event.text)
            is SearchEvent.StoreSearchClicked -> opener.openStore(event.text)
        }
        act(outcome)
    }

    /** A row or chip that opened closes search; one that did not keeps it open and says why (rules 6 and section 3). */
    private fun act(outcome: SearchOutcome) {
        when (outcome) {
            is SearchOutcome.Opened -> {
                outcome.usageKey?.let { key -> viewModelScope.launch { usage.recordOpen(key) } }
                close(discardText = true)
            }

            is SearchOutcome.Kept -> outcome.message?.let { message -> local.update { it.copy(message = message) } }
        }
    }

    /** A card's Allow needs a runtime permission, which only the screen can ask for (section 3). */
    private fun confirm(banner: SearchBanner) {
        bannerSource.confirm(banner)
        banner.permission?.let { permission -> local.update { it.copy(permissionToAsk = permission) } }
    }

    private fun close(discardText: Boolean = false) {
        enterPending = false
        local.update { it.copy(text = if (discardText) "" else it.text, closeRequested = true) }
    }

    private data class LocalState(
        val text: String = "",
        val selectedFilter: SearchSource? = null,
        val message: SearchMessage? = null,
        val permissionToAsk: String? = null,
        val store: StoreApp? = null,
        val closeRequested: Boolean = false,
    )
}
