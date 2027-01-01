package dev.sebesta.dastlauncher.feature.widgets

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DefaultDispatcher
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.CancelReason
import dev.sebesta.dastlauncher.feature.widgets.bind.PlacedWidgetActions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResult
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetActivityResults
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindCoordinator
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetBindStep
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetPlacementMode
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacementStore
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetCatalog
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.resize.WidgetResizePolicy
import dev.sebesta.dastlauncher.feature.widgets.resize.sharingHeightWith
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Suppress("TooManyFunctions")
@HiltViewModel
class WidgetsViewModel @Inject internal constructor(
    private val store: WidgetPlacementStore,
    private val coordinator: WidgetBindCoordinator,
    private val actions: PlacedWidgetActions,
    private val catalog: WidgetCatalog,
    internal val session: WidgetHostSession,
    private val results: WidgetActivityResults,
    @DefaultDispatcher private val dispatcher: CoroutineDispatcher,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val pendingState = WidgetsPendingState(savedState)
    private val state = MutableStateFlow(WidgetsUiState())
    internal val uiState: StateFlow<WidgetsUiState> = state.asStateFlow()

    private val effectChannel = Channel<WidgetsEffect>(Channel.BUFFERED)
    internal val effects: Flow<WidgetsEffect> = effectChannel.receiveAsFlow()

    private val hostSignalFlow = MutableSharedFlow<WidgetHostSignal>(extraBufferCapacity = HOST_SIGNAL_BUFFER)
    internal val hostSignals: SharedFlow<WidgetHostSignal> = hostSignalFlow.asSharedFlow()

    private var windowWidthDp = DEFAULT_WIDTH_DP
    private var windowHeightDp = DEFAULT_HEIGHT_DP
    private var windowDensity = DEFAULT_DENSITY
    private var pickerMode: WidgetPlacementMode = WidgetPlacementMode.Append
    private var pickerOwner: PopupWidgetOwner? = null

    private var addInFlight = false

    private var swept = false

    private val rebinding = mutableSetOf<String>()

    private var pickerGeneration = 0

    @Suppress("TooManyFunctions")
    private val placementTarget = object : WidgetsPlacementTarget {
        override fun openOptions(uuid: String?) {
            if (uuid != null) applyCapabilities(uuid, enterResize = false)
        }

        override fun closeOptions() = state.update { it.copy(options = null) }

        override fun startResize() {
            val uuid = state.value.options?.uuid ?: state.value.homeInline?.uuid ?: return
            applyCapabilities(uuid, enterResize = true)
        }

        override fun resizeHeight(heightDp: Int) {
            val uuid = state.value.resizingUuid ?: state.value.homeInline?.uuid ?: return
            val together = state.value.homeWidgets.sharingHeightWith(uuid).map { it.uuid }.ifEmpty { listOf(uuid) }
            viewModelScope.launch {
                together.forEach { actions.resizeHeight(it, heightDp, windowHeightDp, windowDensity) }
            }
        }

        override fun finishResize() = state.update { it.copy(resizingUuid = null, resizeBounds = null) }

        override fun openWidgetConfigure(isSettings: Boolean) {
            val uuid = state.value.options?.uuid ?: state.value.homeInline?.uuid ?: return
            state.update { it.copy(options = null) }
            viewModelScope.launch {
                val step = if (isSettings) actions.beginWidgetSettings(uuid) else actions.beginReconfigure(uuid)
                step?.let { handle(it) }
            }
        }

        override fun setReplacesClock(uuid: String?, replacesClock: Boolean) {
            if (uuid == null) return
            if (replacesClock) state.update { it.copy(options = null) }
            viewModelScope.launch {
                if (actions.setReplacesClock(uuid, replacesClock)) {
                    signal(WidgetHostSignal.ReplaceClock(uuid, replacesClock))
                }
            }
        }

        override fun setFillsScreen(uuid: String?, fillsScreen: Boolean) {
            if (uuid == null) return
            if (fillsScreen) state.update { it.copy(options = null) }
            viewModelScope.launch {
                if (actions.setFillsScreen(uuid, fillsScreen)) {
                    signal(WidgetHostSignal.FillScreen(uuid, fillsScreen))
                }
            }
        }

        override fun setFullWidth(fullWidth: Boolean) {
            val uuid = state.value.options?.uuid ?: return
            viewModelScope.launch { actions.setFullWidth(uuid, fullWidth) }
        }

        override fun moveWidget(uuid: String?, delta: Int) {
            if (uuid == null) return
            viewModelScope.launch { actions.move(uuid, delta) }
        }

        override fun openStackEditor(uuid: String?) {
            if (uuid != null) state.update { it.copy(stackEditorUuid = uuid, options = null) }
        }

        override fun closeStackEditor() = state.update { it.copy(stackEditorUuid = null) }

        override fun addToStack(uuid: String) {
            val anchor = state.value.stackEditorUuid ?: return
            viewModelScope.launch { actions.stackTogether(anchor, uuid) }
        }

        override fun moveInStack(uuid: String, delta: Int) {
            viewModelScope.launch { actions.moveInStack(uuid, delta) }
        }

        override fun removeFromStack(uuid: String?) {
            if (uuid == null) return
            state.update { it.copy(stackEditorUuid = it.editorAnchorWithout(uuid)) }
            viewModelScope.launch { actions.removeFromStack(uuid) }
        }

        override fun selectStackPage(stackId: String, page: Int) {
            viewModelScope.launch { actions.selectStackPage(stackId, page) }
        }

        override fun removeWidget(uuid: String?) {
            if (uuid == null) return
            signal(WidgetHostSignal.Remove(uuid))
            state.update { current ->
                val clearResize = current.resizingUuid == uuid
                current.copy(
                    options = current.options?.takeUnless { it.uuid == uuid },
                    resizingUuid = if (clearResize) null else current.resizingUuid,
                    resizeBounds = if (clearResize) null else current.resizeBounds,
                )
            }
            viewModelScope.launch { coordinator.remove(uuid) }
        }
    }

    private val eventTarget = object : WidgetsEventTarget {
        override val placement: WidgetsPlacementTarget = placementTarget

        override fun setListening(listening: Boolean) {
            if (listening) {
                session.onStart()
                refreshProviderOwners()
                rebindStale()
            } else {
                session.onStop()
            }
        }

        override fun updateWindowSize(widthDp: Int, heightDp: Int, density: Float) {
            windowWidthDp = widthDp
            windowHeightDp = heightDp
            windowDensity = density
            state.update { it.copy(windowHeightDp = heightDp) }
            val activeUuid = state.value.resizingUuid ?: state.value.options?.uuid
            if (activeUuid != null) applyCapabilities(activeUuid, enterResize = state.value.resizing)
        }

        override fun openPicker(mode: WidgetPlacementMode, owner: PopupWidgetOwner?) {
            pickerGeneration++
            pickerMode = mode
            pickerOwner = owner ?: ownerOf(mode)
            state.update {
                it.copy(picker = WidgetPickerState(), options = null, resizingUuid = null, resizeBounds = null)
            }
            refreshPicker("")
        }

        override fun closePicker() {
            pickerGeneration++
            pickerOwner = null
            state.update { it.copy(picker = null) }
        }

        override fun updateQuery(query: String) = refreshPicker(query)

        override fun togglePickerGroup(groupKey: String) {
            state.update { current ->
                val picker = current.picker ?: return@update current
                val expanded = if (picker.expandedGroupKey == groupKey) null else groupKey
                current.copy(picker = picker.copy(expandedGroupKey = expanded))
            }
        }

        override fun addWidget(selection: ProviderSelection) = add(selection)

        override fun setUpWidget(uuid: String) = setUp(uuid)

        override fun noteAddAnother() {
            signal(WidgetHostSignal.AddAnother(state.value.options?.uuid))
        }

        override fun clearMessage() = state.update { it.copy(message = null) }
    }

    init {
        viewModelScope.launch {
            store.observeHomeInlineList().collect(::onHomeWidgetsChanged)
        }
        viewModelScope.launch {
            store.observeStacks().collect { stacks ->
                state.update { it.copy(homeStacks = stacks) }
            }
        }
        viewModelScope.launch {
            store.observePopupWidgets().collect { widgets ->
                state.update {
                    it.copy(
                        popupWidgets = widgets.filterNot { placement ->
                            placement.profileKind == WidgetProfileKind.PrivateSpace
                        },
                    )
                }
                rebindStale()
            }
        }
        viewModelScope.launch {
            try {
                store.list()
                    .filter { it.profileKind == WidgetProfileKind.PrivateSpace }
                    .forEach { coordinator.remove(it.uuid) }
                val resuming = pendingState.hasActiveResult() || results.pending.value != null
                if (!resuming) coordinator.sweepAbandoned()
                session.sweepOrphans(store.list())
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
            }
            swept = true
            rebindStale()
        }
        viewModelScope.launch { session.providerChanges.collect { rebindStale() } }
        viewModelScope.launch { results.pending.filterNotNull().collect(::finishWithResult) }
    }

    internal fun onEvent(event: WidgetsEvent) = dispatchWidgetsEvent(event, state.value, eventTarget)

    private fun WidgetsUiState.editorAnchorWithout(uuid: String): String? = if (stackEditorUuid == uuid) {
        stackEditor?.pages?.firstOrNull { it.uuid != uuid }?.uuid
    } else {
        stackEditorUuid
    }

    private fun signal(hostSignal: WidgetHostSignal) {
        hostSignalFlow.tryEmit(hostSignal)
    }

    internal suspend fun preview(selection: ProviderSelection): WidgetPreview = withContext(dispatcher) {
        catalog.preview(selection)
    }

    private fun onHomeWidgetsChanged(allWidgets: List<WidgetPlacement>) {
        val widgets = allWidgets.filterNot { it.profileKind == WidgetProfileKind.PrivateSpace }
        state.update { current ->
            val currentOptions = current.options?.let { open ->
                if (open.popup) return@let open
                widgets.firstOrNull { it.uuid == open.uuid }?.let { placement ->
                    WidgetOptionsState.from(placement, widgets, session.infoFor(placement))
                }
            }
            val currentResizing = current.resizingUuid?.takeIf { id ->
                (widgets + current.popupWidgets).any { it.uuid == id }
            }
            current.copy(
                homeWidgets = widgets,
                stackEditorUuid = current.stackEditorUuid?.takeIf { id -> widgets.any { it.uuid == id } },
                options = currentOptions,
                resizingUuid = currentResizing,
                resizeBounds = if (currentResizing != null) current.resizeBounds else null,
            )
        }
        rebindStale()
    }

    private fun applyCapabilities(uuid: String, enterResize: Boolean) {
        val widgets = state.value.homeWidgets + state.value.popupWidgets
        val placement = widgets.firstOrNull { it.uuid == uuid } ?: return
        val popup = placement.hostAppKey != null
        val info = session.infoFor(placement)
        val bounds = info?.takeIf(WidgetResizePolicy::isVerticallyResizable)
            ?.let {
                if (popup) {
                    WidgetResizePolicy.popupBounds(it, windowHeightDp, windowDensity)
                } else {
                    WidgetResizePolicy.sharedBounds(
                        placements = widgets.sharingHeightWith(uuid),
                        infoFor = session::infoFor,
                        windowHeightDp = windowHeightDp,
                        density = windowDensity,
                    )
                }
            }
        state.update { current ->
            if (enterResize) {
                current.copy(
                    options = null,
                    resizingUuid = if (bounds != null) uuid else null,
                    resizeBounds = bounds,
                )
            } else {
                val scope = if (popup) listOf(placement) else widgets.filter { it.hostAppKey == null }
                current.copy(
                    options = WidgetOptionsState.from(placement, scope, info),
                    resizeBounds = bounds,
                )
            }
        }
    }

    private fun add(selection: ProviderSelection) {
        if (addInFlight) return
        addInFlight = true
        val mode = pickerMode
        val owner = pickerOwner
        pendingState.saveMode(mode)
        pickerOwner = null
        state.update { it.copy(picker = null) }
        val widthDp = (windowWidthDp - DEFAULT_INSET_HORIZONTAL_DP).coerceAtLeast(1)
        viewModelScope.launch {
            try {
                handle(coordinator.begin(selection, widthDp, mode, owner))
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
                addInFlight = false
                state.update { it.copy(message = WidgetsMessage.NotAdded) }
            }
        }
    }

    private fun setUp(uuid: String) {
        val target = (state.value.homeWidgets + state.value.popupWidgets).firstOrNull { it.uuid == uuid }
        val provider = target?.let(session::installedProvider)
        if (addInFlight || target == null || provider == null) return
        addInFlight = true
        val mode = WidgetPlacementMode.Replace(uuid)
        pendingState.saveMode(mode)
        val widthDp = (windowWidthDp - DEFAULT_INSET_HORIZONTAL_DP).coerceAtLeast(1)
        viewModelScope.launch {
            try {
                handle(coordinator.beginSetUp(target, provider, widthDp))
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
                addInFlight = false
                state.update { it.copy(message = WidgetsMessage.NotAdded) }
            }
        }
    }

    private fun rebindStale() {
        if (!swept) return
        val widthDp = (windowWidthDp - DEFAULT_INSET_HORIZONTAL_DP).coerceAtLeast(1)
        (state.value.homeWidgets + state.value.popupWidgets)
            .filter { it.appWidgetId != null && it.uuid !in rebinding && session.infoFor(it) == null }
            .forEach { stale ->
                val provider = session.installedProvider(stale) ?: return@forEach
                rebinding += stale.uuid
                viewModelScope.launch {
                    try {
                        coordinator.rebindStale(stale, provider, widthDp)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: RuntimeException) {
                    } finally {
                        rebinding -= stale.uuid
                    }
                }
            }
    }

    private fun ownerOf(mode: WidgetPlacementMode): PopupWidgetOwner? {
        val target = (mode as? WidgetPlacementMode.Replace)?.targetUuid ?: return null
        val placement = (state.value.homeWidgets + state.value.popupWidgets)
            .firstOrNull { it.uuid == target }
        return placement?.hostAppKey?.let(PopupWidgetOwner::fromKey)
    }

    private fun refreshPicker(query: String) {
        state.update { current -> current.picker?.let { current.copy(picker = it.copy(query = query)) } ?: current }
        val generation = pickerGeneration
        viewModelScope.launch {
            val owner = pickerOwner
            val groups = try {
                withContext(dispatcher) {
                    if (owner == null) {
                        catalog.groups(windowHeightDp, query)
                    } else {
                        catalog.popupGroups(owner, windowHeightDp, query)
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
                emptyList()
            }
            if (generation != pickerGeneration) return@launch
            state.update { current ->
                current.picker?.takeIf { it.query == query }?.let { current.copy(picker = it.copy(groups = groups)) }
                    ?: current
            }
        }
    }

    private fun refreshProviderOwners() {
        viewModelScope.launch {
            val owners = try {
                withContext(dispatcher) { catalog.publishingOwnerKeys() }
            } catch (error: CancellationException) {
                throw error
            } catch (_: RuntimeException) {
                return@launch
            }
            state.update { it.copy(providerOwners = owners) }
        }
    }

    private suspend fun finishWithResult(result: WidgetActivityResult) {
        results.take(result)
        val reconfiguring = pendingState.reconfiguringUuid()
        val uuid = pendingState.pendingUuid()
        val mode = pendingState.loadMode()
        when {
            result.requestCode == WidgetHostIds.REQUEST_BIND -> {
                if (uuid != null) handle(coordinator.onBindResult(uuid, result.resultCode, mode))
            }

            reconfiguring != null -> {
                pendingState.clearReconfiguringUuid()
                actions.onReconfigureResult(reconfiguring, result.resultCode)
            }

            uuid != null -> handle(coordinator.onConfigureResult(uuid, result.resultCode, mode))
        }
    }

    private suspend fun handle(step: WidgetBindStep) {
        when (step) {
            is WidgetBindStep.AskBindConsent -> {
                pendingState.setPendingUuid(step.uuid)
                effectChannel.send(WidgetsEffect.OpenBindConsent(step.intent, step.uuid))
            }

            is WidgetBindStep.Configure -> {
                pendingState.setPendingUuid(step.uuid)
                effectChannel.send(WidgetsEffect.OpenConfigure(step.appWidgetId, step.uuid))
            }

            is WidgetBindStep.Reconfigure -> {
                pendingState.setReconfiguringUuid(step.uuid)
                effectChannel.send(
                    WidgetsEffect.OpenConfigure(step.appWidgetId, step.uuid, reconfiguring = true),
                )
            }

            is WidgetBindStep.Placed -> {
                addInFlight = false
                pendingState.clearPending()
            }

            is WidgetBindStep.Cancelled -> {
                addInFlight = false
                pendingState.clearPending()
                if (step.reason != CancelReason.Unknown) state.update { it.copy(message = WidgetsMessage.NotAdded) }
            }
        }
    }

    internal fun onEffectLaunchFailed(effect: WidgetsEffect) {
        viewModelScope.launch {
            when (effect) {
                is WidgetsEffect.OpenBindConsent -> cancelPendingAdd(effect.uuid)

                is WidgetsEffect.OpenConfigure -> {
                    if (effect.reconfiguring) {
                        if (pendingState.reconfiguringUuid() == effect.uuid) {
                            pendingState.clearReconfiguringUuid()
                        }
                    } else {
                        cancelPendingAdd(effect.uuid)
                    }
                }
            }
        }
    }

    private suspend fun cancelPendingAdd(uuid: String) {
        if (pendingState.pendingUuid() == uuid) pendingState.clearPending()
        addInFlight = false
        try {
            coordinator.cancelPending(uuid)
        } catch (error: CancellationException) {
            throw error
        } catch (_: RuntimeException) {
        }
        state.update { it.copy(message = WidgetsMessage.NotAdded) }
    }

    internal companion object {
        const val KEY_PENDING = "pending_placement"
        const val KEY_RECONFIGURE = "reconfiguring_placement"
        const val DEFAULT_WIDTH_DP = 360
        const val DEFAULT_HEIGHT_DP = 640
        const val DEFAULT_DENSITY = 1f
        private const val DEFAULT_INSET_HORIZONTAL_DP = 32
        private const val HOST_SIGNAL_BUFFER = 16
    }
}
