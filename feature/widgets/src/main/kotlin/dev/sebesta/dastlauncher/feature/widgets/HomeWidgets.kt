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
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostIds
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetSlot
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
    LaunchedEffect(widthDp, heightDp) {
        viewModel.onEvent(WidgetsEvent.WindowSized(widthDp, heightDp))
    }
    LaunchedEffect(viewModel, activity) {
        viewModel.effects.collect { activity?.let { host -> open(host, viewModel, it) } }
    }

    state.picker?.let { picker ->
        WidgetPickerSheet(
            state = picker,
            onQueryChange = { viewModel.onEvent(WidgetsEvent.QueryChanged(it)) },
            loadPreview = viewModel::preview,
            onSelect = { viewModel.onEvent(WidgetsEvent.ProviderSelected(it)) },
            onDismiss = { viewModel.onEvent(WidgetsEvent.PickerClosed) },
        )
    }
    state.homeInline?.takeIf { state.optionsOpen }?.let { placement ->
        WidgetOptionsSheet(
            label = placement.savedLabel,
            onReplace = { viewModel.onEvent(WidgetsEvent.PickerOpened) },
            onRemove = { viewModel.onEvent(WidgetsEvent.RemoveRequested) },
            onDismiss = { viewModel.onEvent(WidgetsEvent.OptionsClosed) },
        )
    }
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
                HomeInlineWidgetSlot(
                    placement = current.homeInline,
                    session = viewModel.session,
                    slot = slot,
                    onOptions = { viewModel.onEvent(WidgetsEvent.OptionsOpened) },
                    onReplace = { viewModel.onEvent(WidgetsEvent.PickerOpened) },
                    onRemove = { viewModel.onEvent(WidgetsEvent.RemoveRequested) },
                )
            },
            messagesContent = { modifier -> SnackbarHost(snackbarHost, modifier) },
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
