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
import dev.sebesta.dastlauncher.core.ui.firstframe.FirstFrameReadyWhen
import dev.sebesta.dastlauncher.core.ui.power.ScreenOffEffect
import dev.sebesta.dastlauncher.data.homerole.rememberHomeRoleRequest
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryEvent
import dev.sebesta.dastlauncher.feature.glance.summary.NotificationSummaryViewModel
import dev.sebesta.dastlauncher.feature.home.gesture.ActionButtonTargets
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidNotificationShadeOpener
import dev.sebesta.dastlauncher.feature.home.gesture.AndroidScreenLocker
import dev.sebesta.dastlauncher.feature.home.modes.ModeLifecycleEffect
import dev.sebesta.dastlauncher.feature.home.returning.ClosingApp
import dev.sebesta.dastlauncher.feature.home.returning.ClosingAppReader

@Composable
fun HomeRoute(
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    covered: Boolean = false,
    searchTransition: HomeSearchTransition? = null,
    viewModel: HomeViewModel = hiltViewModel(),
    header: @Composable () -> Unit = {},
    onAddWidget: (() -> Unit)? = null,
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    popupWidgets: PopupWidgets? = null,
    summaryViewModel: NotificationSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReportDrawnWhen { uiState is HomeUiState.Ready }
    FirstFrameReadyWhen(uiState !is HomeUiState.Loading)
    val activity = LocalActivity.current as? ComponentActivity
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.onEvent(HomeEvent.Started) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(HomeEvent.Resumed) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (activity?.isChangingConfigurations != true) viewModel.onEvent(HomeEvent.Stopped)
    }
    ModeLifecycleEffect(
        onTagDiscover = { tagId -> viewModel.onEvent(HomeEvent.ModeNfcTagTapped(tagId)) },
        onScheduleReevaluate = { viewModel.onEvent(HomeEvent.ModeBoundaryReached) },
        renderAnnouncements = false,
    )
    LaunchedEffect(covered) { viewModel.onEvent(HomeEvent.SearchCoveredChanged(covered)) }
    ScreenOffEffect { viewModel.onEvent(HomeEvent.ScreenTurnedOff) }

    val ready = uiState as? HomeUiState.Ready
    val currentOnOpenSearchForRequest by rememberUpdatedState(onOpenSearch)
    RequestEffects(
        searchRequests = ready?.searchRequests ?: 0,
        lockRequests = ready?.lockRequests ?: 0,
        onOpenSearch = { currentOnOpenSearchForRequest() },
        onLockUnavailable = { viewModel.onEvent(HomeEvent.ScreenLockUnavailable) },
    )

    val onEvent = rememberHostEvents(viewModel, summaryViewModel, onOpenSearch, onOpenSettings, onAddWidget)
    HomePressEffect(activity, viewModel::onHomePressed)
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
        loadShortcutRowIcon = rememberShortcutRowIcons(viewModel),
        covered = covered,
        returnLayer = viewModel::returnLayer,
        searchTransition = searchTransition,
    )
}

@Composable
private fun rememberShortcutRowIcons(viewModel: HomeViewModel): suspend (HomeShortcut, Int) -> ShortcutRowIcon? {
    val look by viewModel.shortcutLook.collectAsStateWithLifecycle()
    return remember(viewModel, look) { { shortcut, sizePx -> viewModel.loadShortcutRowIcon(shortcut, sizePx) } }
}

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

    private fun onDastButtonRequest(event: HomeEvent) {
        if (event is HomeEvent.SystemAppRequested) {
            if (!openSystemApp(event.action)) forward(HomeEvent.SystemAppUnavailable)
        } else {
            openNotificationSummary()
        }
    }

    private fun onUsageScreenRequest(event: HomeEvent) {
        val opened = if (event is HomeEvent.OpenScreenTimeRequested) openScreenTime(event.app) else openUsageAccess()
        if (!opened) forward(HomeEvent.SystemAppUnavailable)
    }

    private fun onSystemPaneRequest(event: HomeEvent) {
        val (opened, unavailable) = when (event) {
            HomeEvent.NotificationShadeRequested -> openShade() to HomeEvent.NotificationShadeUnavailable
            HomeEvent.QuickSettingsRequested -> openQuickSettings() to HomeEvent.QuickSettingsUnavailable
            else -> openCamera() to HomeEvent.CameraUnavailable
        }
        if (!opened) forward(unavailable)
    }
}

private fun Context.startActivityOrFalse(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}

@Composable
private fun HomePressEffect(activity: ComponentActivity?, onHomePress: (ClosingApp?) -> Unit) {
    val currentOnHomePress by rememberUpdatedState(onHomePress)
    DisposableEffect(activity) {
        val closingApps = activity?.let(::ClosingAppReader)
        val listener = Consumer<Intent> { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) currentOnHomePress(closingApps?.closingApp(intent))
        }
        activity?.addOnNewIntentListener(listener)
        onDispose { activity?.removeOnNewIntentListener(listener) }
    }
}

@Composable
private fun RequestEffects(
    searchRequests: Int,
    lockRequests: Int,
    onOpenSearch: () -> Unit,
    onLockUnavailable: () -> Unit,
) {
    val screenLocker = remember { AndroidScreenLocker() }
    OncePerRequest(searchRequests, onOpenSearch)
    OncePerRequest(lockRequests) { if (!screenLocker.lock()) onLockUnavailable() }
}
