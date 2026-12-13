package dev.sebesta.dastlauncher.feature.widgets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.feature.widgets.bind.CancelReason
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResult
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindStep
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Public only so the app can ask Hilt for it; everything it exposes is internal to the widgets module. */
@HiltViewModel
class WidgetsViewModel @Inject internal constructor(
    private val store: WidgetPlacementStore,
    private val coordinator: WidgetBindCoordinator,
    private val catalog: WidgetCatalog,
    internal val session: WidgetHostSession,
    private val results: WidgetActivityResults,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val state = MutableStateFlow(WidgetsUiState())
    internal val uiState: StateFlow<WidgetsUiState> = state.asStateFlow()

    private val effectChannel = Channel<WidgetsEffect>(Channel.BUFFERED)
    internal val effects: Flow<WidgetsEffect> = effectChannel.receiveAsFlow()

    private var windowWidthDp = DEFAULT_WIDTH_DP
    private var windowHeightDp = DEFAULT_HEIGHT_DP

    init {
        viewModelScope.launch {
            store.observeHomeInline().collect { placed -> state.update { it.copy(homeInline = placed) } }
        }
        viewModelScope.launch { sweepAtStart() }
        viewModelScope.launch { results.pending.filterNotNull().collect(::finishWithResult) }
    }

    internal fun onEvent(event: WidgetsEvent) {
        when (event) {
            WidgetsEvent.Started -> session.onStart()

            WidgetsEvent.Stopped -> session.onStop()

            is WidgetsEvent.WindowSized -> {
                windowWidthDp = event.widthDp
                windowHeightDp = event.heightDp
            }

            WidgetsEvent.PickerOpened -> openPicker()

            WidgetsEvent.PickerClosed -> closePicker()

            is WidgetsEvent.QueryChanged -> refreshPicker(event.query)

            is WidgetsEvent.ProviderSelected -> add(event.selection)

            WidgetsEvent.OptionsOpened -> state.update {
                if (it.homeInline !=
                    null
                ) {
                    it.copy(optionsOpen = true)
                } else {
                    it
                }
            }

            WidgetsEvent.OptionsClosed -> state.update { it.copy(optionsOpen = false) }

            WidgetsEvent.RemoveRequested -> removeHomeInline()

            WidgetsEvent.MessageShown -> state.update { it.copy(message = null) }
        }
    }

    internal suspend fun preview(selection: ProviderSelection): WidgetPreview = withContext(dispatcher) {
        catalog.preview(selection)
    }

    private fun openPicker() {
        state.update { it.copy(picker = WidgetPickerState(), optionsOpen = false) }
        refreshPicker("")
    }

    private fun closePicker() = state.update { it.copy(picker = null) }

    private fun add(selection: ProviderSelection) {
        closePicker()
        viewModelScope.launch { handle(coordinator.begin(selection, windowWidthDp)) }
    }

    private fun removeHomeInline() {
        val uuid = state.value.homeInline?.uuid ?: return
        state.update { it.copy(optionsOpen = false) }
        viewModelScope.launch { coordinator.remove(uuid) }
    }

    private fun refreshPicker(query: String) {
        state.update { current -> current.picker?.let { current.copy(picker = it.copy(query = query)) } ?: current }
        viewModelScope.launch {
            val groups = withContext(dispatcher) { catalog.groups(windowHeightDp, query) }
            state.update { current ->
                current.picker?.takeIf { it.query == query }?.let { current.copy(picker = it.copy(groups = groups)) }
                    ?: current
            }
        }
    }

    /**
     * A half-added widget is abandoned unless its result is on the way: [KEY_PENDING] survives process death with the
     * activity's saved state, and the activity result is held until this screen takes it (widgets spec rule 13).
     */
    private suspend fun sweepAtStart() {
        val resuming = savedState.contains(KEY_PENDING) || results.pending.value != null
        if (!resuming) coordinator.sweepAbandoned()
        session.sweepOrphans(store.list())
    }

    private suspend fun finishWithResult(result: WidgetActivityResult) {
        results.take(result)
        val uuid = savedState.get<String>(KEY_PENDING) ?: return
        val step = when (result.requestCode) {
            WidgetHostIds.REQUEST_BIND -> coordinator.onBindResult(uuid, result.resultCode)
            else -> coordinator.onConfigureResult(uuid, result.resultCode)
        }
        handle(step)
    }

    private suspend fun handle(step: WidgetBindStep) {
        when (step) {
            is WidgetBindStep.AskBindConsent -> {
                savedState[KEY_PENDING] = step.uuid
                effectChannel.send(WidgetsEffect.OpenBindConsent(step.intent))
            }

            is WidgetBindStep.Configure -> {
                savedState[KEY_PENDING] = step.uuid
                effectChannel.send(WidgetsEffect.OpenConfigure(step.appWidgetId))
            }

            is WidgetBindStep.Placed -> savedState.remove<String>(KEY_PENDING)

            is WidgetBindStep.Cancelled -> {
                savedState.remove<String>(KEY_PENDING)
                if (step.reason != CancelReason.Unknown) state.update { it.copy(message = WidgetsMessage.NotAdded) }
            }
        }
    }

    internal companion object {
        const val KEY_PENDING = "pending_placement"
        const val DEFAULT_WIDTH_DP = 360
        const val DEFAULT_HEIGHT_DP = 640
    }
}
