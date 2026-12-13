package dev.sebesta.dastlauncher.feature.widgets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.feature.widgets.bind.CancelReason
import dev.sebesta.dastlauncher.feature.widgets.bind.PlacedWidgetActions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResult
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindStep
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetReconfigurePolicy
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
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
    private val actions: PlacedWidgetActions,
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
    private var windowDensity = DEFAULT_DENSITY

    init {
        viewModelScope.launch {
            store.observeHomeInline().collect { placed -> state.update { it.copy(homeInline = placed) } }
        }
        viewModelScope.launch {
            // A half-added widget is abandoned unless its result is on the way: [KEY_PENDING] survives process
            // death with the activity's saved state, and the activity result is held until this screen takes it
            // (widgets spec rule 13).
            val resuming = savedState.contains(KEY_PENDING) ||
                savedState.contains(KEY_RECONFIGURE) ||
                results.pending.value != null
            if (!resuming) coordinator.sweepAbandoned()
            session.sweepOrphans(store.list())
        }
        viewModelScope.launch { results.pending.filterNotNull().collect(::finishWithResult) }
    }

    internal fun onEvent(event: WidgetsEvent) {
        when (event) {
            WidgetsEvent.Started -> session.onStart()

            WidgetsEvent.Stopped -> session.onStop()

            is WidgetsEvent.WindowSized -> {
                windowWidthDp = event.widthDp
                windowHeightDp = event.heightDp
                windowDensity = event.density
                if (state.value.optionsOpen || state.value.resizing) refreshWidgetCapabilities()
            }

            WidgetsEvent.PickerOpened -> openPicker()

            WidgetsEvent.PickerClosed -> state.update { it.copy(picker = null) }

            is WidgetsEvent.QueryChanged -> refreshPicker(event.query)

            is WidgetsEvent.ProviderSelected -> add(event.selection)

            else -> onPlacedWidgetEvent(event)
        }
    }

    private fun onPlacedWidgetEvent(event: WidgetsEvent) {
        when (event) {
            WidgetsEvent.OptionsOpened -> openOptions()

            WidgetsEvent.OptionsClosed -> state.update { it.copy(optionsOpen = false) }

            WidgetsEvent.ResizeRequested -> startResize()

            is WidgetsEvent.HeightChanged -> {
                val uuid = state.value.homeInline?.uuid
                if (uuid != null) {
                    viewModelScope.launch {
                        actions.resizeHeight(uuid, event.heightDp, windowHeightDp, windowDensity)
                    }
                }
            }

            WidgetsEvent.ResizeFinished -> state.update { it.copy(resizing = false) }

            WidgetsEvent.ReconfigureRequested -> {
                val uuid = state.value.homeInline?.uuid
                if (uuid != null) {
                    state.update { it.copy(optionsOpen = false) }
                    viewModelScope.launch { actions.beginReconfigure(uuid)?.let { handle(it) } }
                }
            }

            WidgetsEvent.RemoveRequested -> {
                val uuid = state.value.homeInline?.uuid
                if (uuid != null) {
                    state.update { it.copy(optionsOpen = false, resizing = false) }
                    viewModelScope.launch { coordinator.remove(uuid) }
                }
            }

            WidgetsEvent.MessageShown -> state.update { it.copy(message = null) }

            else -> Unit
        }
    }

    internal suspend fun preview(selection: ProviderSelection): WidgetPreview = withContext(dispatcher) {
        catalog.preview(selection)
    }

    private fun openPicker() {
        state.update { it.copy(picker = WidgetPickerState(), optionsOpen = false, resizing = false) }
        refreshPicker("")
    }

    private fun openOptions() {
        if (state.value.homeInline != null) {
            refreshWidgetCapabilities()
            state.update { it.copy(optionsOpen = true) }
        }
    }

    private fun startResize() {
        refreshWidgetCapabilities()
        state.update {
            if (it.homeInline != null && it.canResize) {
                it.copy(optionsOpen = false, resizing = true)
            } else {
                it.copy(optionsOpen = false)
            }
        }
    }

    private fun add(selection: ProviderSelection) {
        state.update { it.copy(picker = null) }
        viewModelScope.launch { handle(coordinator.begin(selection, windowWidthDp)) }
    }

    /** What the options and the resize frame may offer for the placed widget, read back from its provider. */
    private fun refreshWidgetCapabilities() {
        val placement = state.value.homeInline ?: return
        val info = session.infoFor(placement)
        val bounds = info?.takeIf(WidgetResizePolicy::isVerticallyResizable)
            ?.let { WidgetResizePolicy.bounds(it, windowHeightDp, windowDensity) }
        state.update {
            it.copy(
                canResize = bounds != null,
                canReconfigure = WidgetReconfigurePolicy.canReconfigure(info),
                resizeBounds = bounds,
            )
        }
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

    private suspend fun finishWithResult(result: WidgetActivityResult) {
        results.take(result)
        val reconfiguring = savedState.get<String>(KEY_RECONFIGURE)
        val uuid = savedState.get<String>(KEY_PENDING)
        when {
            result.requestCode == WidgetHostIds.REQUEST_BIND -> {
                if (uuid != null) handle(coordinator.onBindResult(uuid, result.resultCode))
            }

            reconfiguring != null -> {
                savedState.remove<String>(KEY_RECONFIGURE)
                // Either answer keeps the placed widget; only the provider's own setup changed.
                actions.onReconfigureResult(reconfiguring, result.resultCode)
            }

            uuid != null -> handle(coordinator.onConfigureResult(uuid, result.resultCode))
        }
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

            is WidgetBindStep.Reconfigure -> {
                savedState[KEY_RECONFIGURE] = step.uuid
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
        const val KEY_RECONFIGURE = "reconfiguring_placement"
        const val DEFAULT_WIDTH_DP = 360
        const val DEFAULT_HEIGHT_DP = 640
        const val DEFAULT_DENSITY = 1f
    }
}
