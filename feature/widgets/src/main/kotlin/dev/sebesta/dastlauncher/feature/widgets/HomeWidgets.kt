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
import dev.sebesta.dastlauncher.feature.widgets.bind.BackgroundActivityOptions
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetPreview
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineSlotActions
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetsSlot
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetOptionsSheet
import dev.sebesta.dastlauncher.feature.widgets.ui.WidgetPickerSheet

/**
 * What home needs from the widgets: a way to open the picker, the slot that draws the widget, and the place where
 * "Widget wasn't added" shows.
 */
@Stable
class HomeWidgets internal constructor(
    val openPicker: () -> Unit,
    private val slotContent: @Composable (WidgetSlotState) -> Unit,
    private val messagesContent: @Composable (Modifier) -> Unit,
) {
    @Composable
    fun Slot(state: WidgetSlotState) = slotContent(state)

    /** Draw it over home, at the bottom. */
    @Composable
    fun Messages(modifier: Modifier = Modifier) = messagesContent(modifier)
}

/**
 * Hosts the widgets for home: keeps the host listening while home is started, answers the system screens a widget
 * add opens, and shows the picker and the options sheet. Call it once, where home is.
 */
@Composable
fun rememberHomeWidgets(viewModel: WidgetsViewModel = hiltViewModel()): HomeWidgets {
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
    LaunchedEffect(viewModel, activity) {
        viewModel.effects.collect { activity?.let { host -> open(host, viewModel, it) } }
    }

    WidgetSheets(state, viewModel::onEvent, viewModel::preview)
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
            slotContent = { slot ->
                val current by viewModel.uiState.collectAsStateWithLifecycle()
                val slotActions = remember(viewModel, current.resizingUuid, current.resizeBounds) {
                    HomeInlineSlotActions(
                        onOptions = { uuid -> viewModel.onEvent(WidgetsEvent.WidgetOptionsOpened(uuid)) },
                        onReplace = { uuid -> viewModel.onEvent(WidgetsEvent.ReplaceWidgetRequested(uuid)) },
                        onRemove = { uuid -> viewModel.onEvent(WidgetsEvent.RemoveWidgetRequested(uuid)) },
                        onMoveUp = { uuid -> viewModel.onEvent(WidgetsEvent.WidgetMoveUpRequested(uuid)) },
                        onMoveDown = { uuid -> viewModel.onEvent(WidgetsEvent.WidgetMoveDownRequested(uuid)) },
                        resizingUuid = current.resizingUuid,
                        resizeBounds = current.resizeBounds,
                        onResizeHeight = { viewModel.onEvent(WidgetsEvent.HeightChanged(it)) },
                        onResizeEnd = { viewModel.onEvent(WidgetsEvent.ResizeFinished) },
                    )
                }
                HomeInlineWidgetsSlot(
                    placements = current.homeWidgets,
                    session = viewModel.session,
                    slot = slot,
                    actions = slotActions,
                    windowHeightDp = current.windowHeightDp,
                )
            },
            messagesContent = { modifier -> SnackbarHost(snackbarHost, modifier) },
        )
    }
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
