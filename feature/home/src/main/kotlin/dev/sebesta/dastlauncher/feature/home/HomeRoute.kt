package dev.sebesta.dastlauncher.feature.home

import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.util.Consumer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.homerole.rememberHomeRoleRequest
import dev.sebesta.dastlauncher.feature.home.gesture.ActionButtonTargets
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidNotificationShadeOpener
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidScreenLocker

/**
 * Home with its view model: the entry point the app shows while DastLauncher is the home app.
 *
 * @param onOpenSearch called when the user asks for search: a swipe up on home at rest, the action button, the
 *   "Search" action, or Home pressed on a settled home. The host decides how search is shown.
 * @param covered whether an overlay the host owns, such as search, is above home. Home then treats a Home press
 *   as one that closes an overlay rather than as the binding (gestures spec rule 13), and the overlay closing
 *   breaks the settle.
 * @param onOpenSettings called when the user taps the "Settings" row at the end of the app list, or uses the
 *   "Settings" action. The host decides how settings are shown.
 * @param header the glance header, drawn in the header zone above the column; it takes no height while empty.
 * @param onAddWidget called when the user asks for the widget picker: the home-menu "Widgets" / "Add widget" rows or
 *   the "Add widget" TalkBack action. Null when the host has no widgets.
 * @param widget the inline widget at the start of the column; the host fills the slot state home gives it.
 * @param setupCards the dismissible setup cards in the leading slot, after the recently installed card; the host
 *   supplies them (they live in `:feature:settings`) and null leaves the slot to the cards home owns.
 */
@Composable
fun HomeRoute(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel(),
    header: @Composable () -> Unit = {},
    onAddWidget: (() -> Unit)? = null,
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(HomeEvent.Started) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.onEvent(HomeEvent.Stopped) }
    LaunchedEffect(covered) { viewModel.onEvent(HomeEvent.SearchCoveredChanged(covered)) }

    val ready = uiState as? HomeUiState.Ready
    val currentOnOpenSearchForRequest by rememberUpdatedState(onOpenSearch)
    RequestEffects(
        searchRequests = ready?.searchRequests ?: 0,
        lockRequests = ready?.lockRequests ?: 0,
        onOpenSearch = { currentOnOpenSearchForRequest() },
        onLockUnavailable = { viewModel.onEvent(HomeEvent.ScreenLockUnavailable) },
    )

    val context = LocalContext.current
    val shadeOpener = remember(context) { AndroidNotificationShadeOpener(context.applicationContext) }
    val buttonTargets = remember(context) { ActionButtonTargets(context) }

    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        // Pressing Home while home is open delivers a new intent to the single-task activity.
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.onEvent(HomeEvent.HomePressed)
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }

    val currentOnOpenSearch by rememberUpdatedState(onOpenSearch)
    val currentOnAddWidget by rememberUpdatedState(onAddWidget)
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)
    val requestHomeRole = rememberHomeRoleRequest()
    val hostActions = HomeHostActions(
        openSearch = { currentOnOpenSearch() },
        openSettings = { currentOnOpenSettings() },
        openAddWidget = { currentOnAddWidget?.invoke() },
        openCamera = { buttonTargets.openCamera() },
        openButtonSettings = { buttonTargets.openButtonSettings() },
        openShade = { shadeOpener.open() },
        openQuickSettings = { shadeOpener.openQuickSettings() },
        requestHomeRole = { requestHomeRole() },
        openWallpaper = {
            val chooser = Intent(Intent.ACTION_SET_WALLPAPER)
            if (chooser.resolveActivity(context.packageManager) != null) {
                context.startActivity(chooser)
            }
        },
        forward = viewModel::onEvent,
    )
    HomeScreen(
        state = uiState,
        onEvent = hostActions::onEvent,
        modifier = modifier,
        header = header,
        widget = widget,
        setupCards = setupCards,
        loadIconPackPreview = viewModel::loadIconPackPreview,
        loadShortcutIcon = viewModel::loadShortcutIcon,
    )
}

/** Host-owned intents the route carries out without the view model. */
private class HomeHostActions(
    private val openSearch: () -> Unit,
    private val openSettings: () -> Unit,
    private val openAddWidget: () -> Unit,
    private val openCamera: () -> Boolean,
    private val openButtonSettings: () -> Unit,
    private val openShade: () -> Boolean,
    private val openQuickSettings: () -> Boolean,
    private val requestHomeRole: () -> Unit,
    private val openWallpaper: () -> Unit,
    private val forward: (HomeEvent) -> Unit,
) {
    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OpenSearchRequested -> openSearch()

            HomeEvent.NotificationShadeRequested ->
                if (!openShade()) forward(HomeEvent.NotificationShadeUnavailable)

            HomeEvent.QuickSettingsRequested ->
                if (!openQuickSettings()) forward(HomeEvent.QuickSettingsUnavailable)

            HomeEvent.OpenSettingsRequested -> openSettings()

            HomeEvent.SetAsHomeRequested -> requestHomeRole()

            HomeEvent.CameraRequested -> if (!openCamera()) forward(HomeEvent.CameraUnavailable)

            HomeEvent.ActionButtonSettingsRequested -> openButtonSettings()

            HomeEvent.AddWidgetRequested -> openAddWidget()

            HomeEvent.WallpaperRequested -> openWallpaper()

            else -> forward(event)
        }
    }
}

/** The count-driven requests home raises: search to show, and a lock the service may refuse. */
@Composable
private fun RequestEffects(
    searchRequests: Int,
    lockRequests: Int,
    onOpenSearch: () -> Unit,
    onLockUnavailable: () -> Unit,
) {
    val currentOnOpenSearch by rememberUpdatedState(onOpenSearch)
    val currentOnLockUnavailable by rememberUpdatedState(onLockUnavailable)
    LaunchedEffect(searchRequests) {
        if (searchRequests > 0) currentOnOpenSearch()
    }
    val screenLocker = remember { AndroidScreenLocker() }
    LaunchedEffect(lockRequests) {
        if (lockRequests > 0 && !screenLocker.lock()) currentOnLockUnavailable()
    }
}
