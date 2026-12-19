package dev.sebesta.dastlauncher.feature.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.ReportDrawnWhen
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
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.homerole.rememberHomeRoleRequest
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryEvent
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryViewModel
import dev.sebesta.dastlauncher.feature.home.gesture.ActionButtonTargets
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidNotificationShadeOpener
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidScreenLocker
import dev.sebesta.dastlauncher.feature.home.modes.ModeLifecycleEffect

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
 * @param popupWidgets the widgets that live inside the app sheet, the row popup and the folder sheet (W7 and W8);
 *   null leaves every popup without a widget.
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
    popupWidgets: PopupWidgets? = null,
    summaryViewModel: NotificationSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // Tells the system, and the startup benchmark's time to full display, when the rows are on screen rather than the
    // loading state: the first frame alone says nothing about when home became usable.
    ReportDrawnWhen { uiState is HomeUiState.Ready }
    val activity = LocalActivity.current as? ComponentActivity
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(HomeEvent.Started) }
    // A rotation, a dark-mode switch or a window resize stops the activity only to recreate it: the user has not
    // left home, so the open sheets, popups and the list must survive it rather than close as on a real stop.
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) viewModel.onEvent(HomeEvent.Stopped)
    }
    // Mode triggers (D8/D12/D13): the effect owns the foreground-only NFC reader (ON_RESUME starts it,
    // ON_PAUSE stops it first), the clock/timezone receiver, and starting the lifecycle controller, which
    // arms the one inexact boundary alarm and applies/restores the mode wallpaper. The alarm itself needs
    // no host code: its manifest receiver (exported=false) calls the controller directly. A tag tap and a
    // boundary/clock re-evaluation are also fed to the view model, whose snapshot drives the overlay, the
    // undo commit and the switcher, so the two never disagree about which mode is showing. Announcements
    // are not rendered here: HomeContent's live region (and the mode-notice snackbar for an unknown tag or
    // a kept pin) already speaks them, and exactly one channel may speak or TalkBack says it twice.
    ModeLifecycleEffect(
        onTagDiscover = { tagId -> viewModel.onEvent(HomeEvent.ModeNfcTagTapped(tagId)) },
        onScheduleReevaluate = { viewModel.onEvent(HomeEvent.ModeBoundaryReached) },
        renderAnnouncements = false,
    )
    LaunchedEffect(covered) { viewModel.onEvent(HomeEvent.SearchCoveredChanged(covered)) }

    val ready = uiState as? HomeUiState.Ready
    val currentOnOpenSearchForRequest by rememberUpdatedState(onOpenSearch)
    RequestEffects(
        searchRequests = ready?.searchRequests ?: 0,
        lockRequests = ready?.lockRequests ?: 0,
        onOpenSearch = { currentOnOpenSearchForRequest() },
        onLockUnavailable = { viewModel.onEvent(HomeEvent.ScreenLockUnavailable) },
    )

    // The glance header's own summary view model, shared through the activity's store: opening it here shows the
    // sheet the header draws (parity N5), so home needs no second summary.
    val onEvent = rememberHostEvents(viewModel, summaryViewModel, onOpenSearch, onOpenSettings, onAddWidget)
    HomePressEffect(activity) { viewModel.onEvent(HomeEvent.HomePressed) }
    HomeScreen(
        state = uiState,
        onEvent = onEvent,
        modifier = modifier,
        header = header,
        widget = widget,
        setupCards = setupCards,
        popupWidgets = popupWidgets,
        loadIconPackPreview = viewModel::loadIconPackPreview,
        loadShortcutIcon = viewModel::loadShortcutIcon,
        loadShortcutRowIcon = viewModel::loadShortcutRowIcon,
    )
}

/**
 * Home's event handler: the host-owned intents carried out here, everything else passed to [viewModel]. Built once and
 * read through updated states: a new instance on every recomposition gave HomeScreen a new onEvent each time, so a
 * search opening or any state change recomposed all of home instead of skipping it.
 */
@Composable
private fun rememberHostEvents(
    viewModel: HomeViewModel,
    summaryViewModel: NotificationSummaryViewModel,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddWidget: (() -> Unit)?,
): (HomeEvent) -> Unit {
    val context = LocalContext.current
    val shadeOpener = remember(context) { AndroidNotificationShadeOpener(context.applicationContext) }
    val buttonTargets = remember(context) { ActionButtonTargets(context) }
    val currentOnOpenSearch by rememberUpdatedState(onOpenSearch)
    val currentOnAddWidget by rememberUpdatedState(onAddWidget)
    val currentOnOpenSettings by rememberUpdatedState(onOpenSettings)
    val currentRequestHomeRole by rememberUpdatedState(rememberHomeRoleRequest())
    return remember(viewModel, summaryViewModel, context, shadeOpener, buttonTargets) {
        HomeHostActions(
            openSearch = { currentOnOpenSearch() },
            openSettings = { currentOnOpenSettings() },
            openAddWidget = { currentOnAddWidget?.invoke() },
            openCamera = { buttonTargets.openCamera() },
            openSystemApp = buttonTargets::openSystemApp,
            openNotificationSummary = { summaryViewModel.onEvent(NotificationSummaryEvent.Opened) },
            openShade = { shadeOpener.open() },
            openQuickSettings = { shadeOpener.openQuickSettings() },
            requestHomeRole = { currentRequestHomeRole() },
            openWallpaper = {
                val chooser = Intent(Intent.ACTION_SET_WALLPAPER)
                if (chooser.resolveActivity(context.packageManager) != null) {
                    context.startActivity(chooser)
                }
            },
            openScreenTime = { app ->
                viewModel.screenTimeIntent(app)?.let { context.startActivityOrFalse(it) } ?: true
            },
            openUsageAccess = { context.startActivityOrFalse(viewModel.usageAccessIntent()) },
            installPrivateApps = { viewModel.installPrivateApps(context) },
            openPrivateSettings = { viewModel.openPrivateSpaceSettings(context) },
            forward = viewModel::onEvent,
        )::onEvent
    }
}

/** Host-owned intents the route carries out without the view model. */
private class HomeHostActions(
    private val openSearch: () -> Unit,
    private val openSettings: () -> Unit,
    private val openAddWidget: () -> Unit,
    private val openCamera: () -> Boolean,
    private val openSystemApp: (DastButtonAction) -> Boolean,
    private val openNotificationSummary: () -> Unit,
    private val openShade: () -> Boolean,
    private val openQuickSettings: () -> Boolean,
    private val requestHomeRole: () -> Unit,
    private val openWallpaper: () -> Unit,
    private val openScreenTime: (AppEntry) -> Boolean,
    private val openUsageAccess: () -> Boolean,
    private val installPrivateApps: () -> Unit,
    private val openPrivateSettings: () -> Unit,
    private val forward: (HomeEvent) -> Unit,
) {
    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.OpenSearchRequested -> openSearch()

            HomeEvent.NotificationShadeRequested,
            HomeEvent.QuickSettingsRequested,
            HomeEvent.CameraRequested,
            -> onSystemPaneRequest(event)

            HomeEvent.OpenSettingsRequested -> openSettings()

            HomeEvent.SetAsHomeRequested -> requestHomeRole()

            HomeEvent.NotificationSummaryRequested, is HomeEvent.SystemAppRequested -> onDastButtonRequest(event)

            HomeEvent.AddWidgetRequested -> openAddWidget()

            HomeEvent.WallpaperRequested -> openWallpaper()

            is HomeEvent.OpenScreenTimeRequested, HomeEvent.GrantUsageAccessRequested -> onUsageScreenRequest(event)

            HomeEvent.PrivateSpaceInstallApps -> installPrivateApps()

            HomeEvent.PrivateSpaceSettings -> openPrivateSettings()

            else -> forward(event)
        }
    }

    /** The Dast Button's host-side actions: the glance header's summary sheet, or a default system app. */
    private fun onDastButtonRequest(event: HomeEvent) {
        if (event is HomeEvent.SystemAppRequested) {
            if (!openSystemApp(event.action)) forward(HomeEvent.SystemAppUnavailable)
        } else {
            openNotificationSummary()
        }
    }

    /** A settings screen some builds or work profiles leave out: say so instead of crashing home. */
    private fun onUsageScreenRequest(event: HomeEvent) {
        val opened = if (event is HomeEvent.OpenScreenTimeRequested) openScreenTime(event.app) else openUsageAccess()
        if (!opened) forward(HomeEvent.SystemAppUnavailable)
    }

    /** The system panes the host opens directly; a refusal goes back to the view model as a notice. */
    private fun onSystemPaneRequest(event: HomeEvent) {
        val (opened, unavailable) = when (event) {
            HomeEvent.NotificationShadeRequested -> openShade() to HomeEvent.NotificationShadeUnavailable
            HomeEvent.QuickSettingsRequested -> openQuickSettings() to HomeEvent.QuickSettingsUnavailable
            else -> openCamera() to HomeEvent.CameraUnavailable
        }
        if (!opened) forward(unavailable)
    }
}

/** Starts [intent], or returns false when no activity on this device handles it. */
private fun Context.startActivityOrFalse(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}

/** Pressing Home while home is open delivers a new intent to the single-task activity. */
@Composable
private fun HomePressEffect(activity: ComponentActivity?, onHomePress: () -> Unit) {
    val currentOnHomePress by rememberUpdatedState(onHomePress)
    DisposableEffect(activity) {
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) currentOnHomePress()
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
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
