package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds
import dev.sebesta.dastlauncher.feature.widgets.bind.BackgroundActivityOptions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.ui.ClockReplacementContent
import dev.sebesta.dastlauncher.feature.widgets.ui.FillScreenWidget
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineSlotActions
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetsSlot
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetFillHost
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsSheet
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerSheet
import dev.sebesta.dastlauncher.feature.widgets.ui.hostedWidgetOptionActions
import kotlinx.coroutines.flow.StateFlow

/**
 * What home needs from the widgets: a way to open the picker, the slot that draws the widget, and the place where
 * "Widget wasn't added" shows.
 */
@Stable
class HomeWidgets internal constructor(
    val openPicker: () -> Unit,
    val exitFillScreen: () -> Unit,
    private val state: StateFlow<WidgetsUiState>,
    private val slotContent: @Composable (WidgetSlotState) -> Unit,
    private val clockContent: @Composable (WidgetSlotState, Modifier) -> Unit,
    private val messagesContent: @Composable (Modifier) -> Unit,
) {
    @Composable
    fun Slot(state: WidgetSlotState) = slotContent(state)

    /** Draw it over home, at the bottom. */
    @Composable
    fun Messages(modifier: Modifier = Modifier) = messagesContent(modifier)

    /** The widget covering the screen, or null while every widget stays in its slot. */
    @Composable
    fun fillingWidget(): FillingWidget? {
        val current by state.collectAsStateWithLifecycle()
        val placement = current.homeWidgets.firstOrNull { it.fillsScreen } ?: return null
        return FillingWidget(uuid = placement.uuid, label = placement.savedLabel)
    }

    /** True while a placed widget stands in for the glance clock; the date stays below it. */
    @Composable
    fun hasClockReplacement(): Boolean {
        val current by state.collectAsStateWithLifecycle()
        return current.homeWidgets.any { it.replacesClock && !it.fillsScreen }
    }

    /** Draws the clock-replacing widget into home's header slot; call only while [hasClockReplacement] is true. */
    @Composable
    fun ClockReplacement(slot: WidgetSlotState, modifier: Modifier = Modifier) {
        clockContent(slot, modifier)
    }
}

/**
 * Hosts the widgets for home: keeps the host listening while home is started, answers the system screens a widget
 * add opens, and shows the picker, the options sheet and the fill-screen window. Call it once, where home is.
 *
 * [onReplaceClock], [onFillScreen], [onAddAnother] and [onRemove] are advisory: the placement flags and this
 * module's own sheets already do the work, so a host only needs them to mirror state it keeps elsewhere.
 */
@Composable
fun rememberHomeWidgets(
    viewModel: WidgetsViewModel = hiltViewModel(),
    onReplaceClock: (uuid: String, replacesClock: Boolean) -> Unit = { _, _ -> },
    onFillScreen: (uuid: String, fillsScreen: Boolean) -> Unit = { _, _ -> },
    onAddAnother: () -> Unit = {},
    onRemove: (uuid: String) -> Unit = {},
): HomeWidgets {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalActivity.current
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    val widthDp = with(density) { windowSize.width.toDp().value.toInt() }
    val heightDp = with(density) { windowSize.height.toDp().value.toInt() }

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(WidgetsEvent.Started) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onEvent(WidgetsEvent.Stopped) }
    LaunchedEffect(widthDp, heightDp, density.density) {
        viewModel.onEvent(WidgetsEvent.WindowSized(widthDp, heightDp, density.density))
    }
    val hooks = remember(onReplaceClock, onFillScreen, onAddAnother, onRemove) {
        HostHooks(onReplaceClock, onFillScreen, onAddAnother, onRemove)
    }
    LaunchedEffect(viewModel, activity) {
        viewModel.effects.collect { activity?.let { host -> open(host, viewModel, it) } }
    }
    LaunchedEffect(viewModel, hooks) {
        viewModel.hostSignals.collect { deliverHostSignal(it, hooks) }
    }

    WidgetSheets(state, viewModel::onEvent, viewModel::preview)
    FillScreenOverlay(state, viewModel.session, viewModel::onEvent)
    val snackbarHost = remember { SnackbarHostState() }
    val notAdded = stringResource(R.string.widgets_not_added)
    LaunchedEffect(state.message) {
        if (state.message == WidgetsMessage.NotAdded) {
            viewModel.onEvent(WidgetsEvent.MessageShown)
            snackbarHost.showSnackbar(notAdded)
        }
    }
    return remember(viewModel, snackbarHost) {
        HomeWidgets(
            openPicker = { viewModel.onEvent(WidgetsEvent.PickerOpened) },
            exitFillScreen = {
                val uuid = viewModel.uiState.value.homeWidgets.firstOrNull { it.fillsScreen }?.uuid
                if (uuid != null) viewModel.onEvent(WidgetsEvent.WidgetFillsScreenRequested(uuid, false))
            },
            state = viewModel.uiState,
            slotContent = { slot ->
                HomeInlineSlotContent(viewModel.uiState, viewModel.session, viewModel::onEvent, slot)
            },
            clockContent = { slot, modifier ->
                ClockReplacementContent(
                    uiState = viewModel.uiState,
                    session = viewModel.session,
                    actions = placedActions(viewModel::onEvent),
                    slot = slot,
                    modifier = modifier,
                )
            },
            messagesContent = { modifier -> SnackbarHost(snackbarHost, modifier) },
        )
    }
}

private class HostHooks(
    val onReplaceClock: (String, Boolean) -> Unit,
    val onFillScreen: (String, Boolean) -> Unit,
    val onAddAnother: () -> Unit,
    val onRemove: (String) -> Unit,
)

private fun deliverHostSignal(
    signal: WidgetHostSignal,
    hooks: HostHooks,
) {
    when (signal) {
        is WidgetHostSignal.ReplaceClock -> {
            hooks.onReplaceClock(signal.uuid, signal.replacesClock)
        }

        is WidgetHostSignal.FillScreen -> hooks.onFillScreen(signal.uuid, signal.fillsScreen)

        is WidgetHostSignal.AddAnother -> hooks.onAddAnother()

        is WidgetHostSignal.Remove -> hooks.onRemove(signal.uuid)
    }
}

@Composable
private fun FillScreenOverlay(
    state: WidgetsUiState,
    session: WidgetHostSession,
    onEvent: (WidgetsEvent) -> Unit,
) {
    val filling = state.homeWidgets.firstOrNull { it.fillsScreen } ?: return
    val optionActions = hostedWidgetOptionActions(placement = filling, actions = placedActions(onEvent))
    WidgetFillHost(
        label = filling.savedLabel,
        onExit = { onEvent(WidgetsEvent.WidgetFillsScreenRequested(filling.uuid, false)) },
    ) {
        FillScreenWidget(
            placement = filling,
            session = session,
            windowHeightDp = state.windowHeightDp,
            onOptions = { onEvent(WidgetsEvent.WidgetOptionsOpened(filling.uuid)) },
            optionActions = optionActions,
            onRemove = { onEvent(WidgetsEvent.RemoveWidgetRequested(filling.uuid)) },
            onReplace = { onEvent(WidgetsEvent.ReplaceWidgetRequested(filling.uuid)) },
        )
    }
}

@Composable
private fun HomeInlineSlotContent(
    uiState: StateFlow<WidgetsUiState>,
    session: WidgetHostSession,
    onEvent: (WidgetsEvent) -> Unit,
    slot: WidgetSlotState,
) {
    val current by uiState.collectAsStateWithLifecycle()
    val slotActions = remember(onEvent, current.resizingUuid, current.resizeBounds) {
        placedActions(onEvent, current.resizingUuid, current.resizeBounds)
    }
    HomeInlineWidgetsSlot(
        placements = current.homeWidgets,
        session = session,
        slot = slot,
        actions = slotActions,
        windowHeightDp = current.windowHeightDp,
        stacks = current.homeStacks,
    )
}

/** The picker and the widget options, each only while its state says it is open. */
@Composable
private fun WidgetSheets(
    state: WidgetsUiState,
    onEvent: (WidgetsEvent) -> Unit,
    loadPreview: suspend (ProviderSelection) -> WidgetPreview,
) {
    state.picker?.let { picker ->
        WidgetPickerSheet(
            state = picker,
            onQueryChange = { onEvent(WidgetsEvent.QueryChanged(it)) },
            onToggleGroup = { onEvent(WidgetsEvent.PickerGroupToggled(it)) },
            loadPreview = loadPreview,
            onSelect = { onEvent(WidgetsEvent.ProviderSelected(it)) },
            onDismiss = { onEvent(WidgetsEvent.PickerClosed) },
        )
    }
    state.options?.let { options ->
        WidgetOptionsSheet(
            state = options,
            onEvent = onEvent,
            onDismiss = { onEvent(WidgetsEvent.OptionsClosed) },
        )
    }
}

private fun placedActions(
    onEvent: (WidgetsEvent) -> Unit,
    resizingUuid: String? = null,
    resizeBounds: WidgetHeightBounds? = null,
) = HomeInlineSlotActions(
    onOptions = { uuid -> onEvent(WidgetsEvent.WidgetOptionsOpened(uuid)) },
    onReplace = { uuid -> onEvent(WidgetsEvent.ReplaceWidgetRequested(uuid)) },
    onRemove = { uuid -> onEvent(WidgetsEvent.RemoveWidgetRequested(uuid)) },
    onReplaceClock = { uuid, replacesClock -> onEvent(WidgetsEvent.WidgetReplacesClockRequested(uuid, replacesClock)) },
    onFillScreen = { uuid, fills -> onEvent(WidgetsEvent.WidgetFillsScreenRequested(uuid, fills)) },
    onAddAnother = { onEvent(WidgetsEvent.AddAnotherRequested) },
    onMoveUp = { uuid -> onEvent(WidgetsEvent.WidgetMoveUpRequested(uuid)) },
    onMoveDown = { uuid -> onEvent(WidgetsEvent.WidgetMoveDownRequested(uuid)) },
    onAddToStack = { uuid -> onEvent(WidgetsEvent.WidgetAddToStackRequested(uuid)) },
    onRemoveFromStack = { uuid -> onEvent(WidgetsEvent.WidgetRemoveFromStackRequested(uuid)) },
    onStackPageSelected = { stackId, page -> onEvent(WidgetsEvent.StackPageSelected(stackId, page)) },
    resizingUuid = resizingUuid,
    resizeBounds = resizeBounds,
    onResizeHeight = { onEvent(WidgetsEvent.HeightChanged(it)) },
    onResizeEnd = { onEvent(WidgetsEvent.ResizeFinished) },
)

@Suppress("DEPRECATION") // The host starts the configure screen, so only onActivityResult hears its answer.
private fun open(activity: Activity, viewModel: WidgetsViewModel, effect: WidgetsEffect) {
    when (effect) {
        is WidgetsEffect.OpenBindConsent -> activity.startActivityForResult(effect.intent, WidgetHostIds.REQUEST_BIND)

        is WidgetsEffect.OpenConfigure -> viewModel.session.startConfigure(
            activity = activity,
            appWidgetId = effect.appWidgetId,
            requestCode = WidgetHostIds.REQUEST_CONFIGURE,
            options = BackgroundActivityOptions.forConfigureLaunch(),
        )
    }
}
