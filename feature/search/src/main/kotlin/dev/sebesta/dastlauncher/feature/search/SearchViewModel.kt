package dev.sebesta.dastlauncher.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.SearchEngine
import dev.sebesta.dastlauncher.data.search.SearchResponse
import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.ToolResult
import dev.sebesta.dastlauncher.data.search.TypedValueResult
import dev.sebesta.dastlauncher.data.search.WebResult
import dev.sebesta.dastlauncher.data.search.apps.searchableApps
import dev.sebesta.dastlauncher.data.search.apps.toSearchId
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.data.AppStarter
import dev.sebesta.dastlauncher.feature.search.data.ChipRunner
import dev.sebesta.dastlauncher.feature.search.data.ResultCopier
import dev.sebesta.dastlauncher.feature.search.data.SearchBannerSource
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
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
    private val appStarter: AppStarter,
    private val copier: ResultCopier,
    private val chipRunner: ChipRunner,
    private val bannerSource: SearchBannerSource,
) : ViewModel() {
    private val local = MutableStateFlow(LocalState())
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
            is SearchEvent.AppClicked -> launch(event.app.appId, event.app.label)
            is SearchEvent.ResultCopied -> copy(event.text)
            is SearchEvent.ChipClicked -> run(event.chip)
            is SearchEvent.FilterSelected -> local.update { it.copy(selectedFilter = event.source) }
            is SearchEvent.BannerConfirmed -> bannerSource.confirm(event.banner)
            is SearchEvent.BannerDismissed -> viewModelScope.launch { bannerSource.dismiss(event.banner) }
            SearchEvent.MessageShown -> local.update { it.copy(message = null) }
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
            selectedFilter = local.selectedFilter?.takeIf { it in mapped.filters },
            message = local.message,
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
        current.bestMatch?.let(::open)
    }

    private fun open(result: SearchResult) {
        val text = local.value.text.trim()
        when (result) {
            is EntryResult -> launch(appIndex.index.value.appIdOf(result), result.entry.title)
            is ToolResult.Calculation -> (result.result as? CalculatorResult.Value)?.let { copy(it.text) }
            is ToolResult.Conversion -> result.result.lines.firstOrNull()?.let { copy(it.number) }
            is TypedValueResult -> run(ActionChip.Typed(result.value.actions.first(), result.value))
            is WebResult -> run(ActionChip.Web(result.engine.id, result.engine.name, text, result.url))
        }
    }

    /** Opens through the index entry, which carries the right profile; the row's own label is only for the message. */
    private fun launch(id: AppEntryId?, label: String) {
        val app = appIndex.index.value.searchableApps().firstOrNull { it.id == id }
        if (app == null || !appStarter.start(app.id)) {
            showMessage(SearchMessage.AppUnavailable(label))
            if (id != null) appIndex.recheckPackage(id.packageName, id.profileSerial)
            return
        }
        appIndex.markLaunched(app.id)
        app.usageKey()?.let { key -> viewModelScope.launch { usage.recordOpen(key) } }
        close(discardText = true)
    }

    private fun copy(text: String) {
        if (copier.copy(text)) showMessage(SearchMessage.Copied)
    }

    private fun run(chip: ActionChip) {
        if (chipRunner.run(chip)) close(discardText = true) else showMessage(SearchMessage.NothingCanOpen)
    }

    private fun close(discardText: Boolean = false) {
        enterPending = false
        local.update { it.copy(text = if (discardText) "" else it.text, closeRequested = true) }
    }

    private fun showMessage(message: SearchMessage) = local.update { it.copy(message = message) }

    private data class LocalState(
        val text: String = "",
        val selectedFilter: SearchSource? = null,
        val message: SearchMessage? = null,
        val closeRequested: Boolean = false,
    )
}
