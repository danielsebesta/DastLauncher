package dev.sebesta.dastlauncher.home

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.HomeActivity
import dev.sebesta.dastlauncher.SettingsActivity
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.glance.GlanceRoute
import dev.sebesta.dastlauncher.feature.glance.LocalGlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeViewModel
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.homeMessagePlacement
import dev.sebesta.dastlauncher.feature.home.rememberHomeRailSetup
import dev.sebesta.dastlauncher.feature.search.SearchRoute
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.SetupCardsRoute
import dev.sebesta.dastlauncher.feature.settings.whatsnew.WhatsNewAfterUpdate
import dev.sebesta.dastlauncher.feature.widgets.HomeWidgets
import dev.sebesta.dastlauncher.feature.widgets.rememberHomeWidgets
import dev.sebesta.dastlauncher.icons.ProvideLauncherIcons
import dev.sebesta.dastlauncher.notifications.ProvideNotificationPictures
import dev.sebesta.dastlauncher.feature.home.HomeRoute as FeatureHomeRoute

@Composable
@Suppress("LongMethod")
fun HomeRoute(
    modifier: Modifier = Modifier,
    searchCommands: SearchCommandsViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val openSettings = rememberOpenSettings()
    ProvideLauncherIcons {
        val widgets = rememberHomeWidgets(
            onReplaceClock = { _, _ -> },
            onFillScreen = { _, _ -> },
            onAddAnother = {},
            onRemove = {},
            railSetup = rememberHomeRailSetup(homeViewModel),
        )
        val popupWidgets = rememberPopupWidgets(widgets)
        val fillingWidget = widgets.fillingWidget()
        var newsShown by remember { mutableStateOf(false) }
        CloseOnHomeButton(enabled = fillingWidget != null) { widgets.exitFillScreen() }
        Box(modifier.fillMaxSize()) {
            ProvideNotificationPictures {
                HomeWithSearch(
                    home = { onOpenSearch, covered, homeModifier, searchTransition ->
                        FeatureHomeRoute(
                            onOpenSearch = { onOpenSearch("") },
                            onOpenSettings = openSettings,
                            modifier = homeModifier,
                            searchTransition = searchTransition,
                            covered = covered || fillingWidget != null || newsShown,
                            header = { HomeHeader(widgets) },
                            onAddWidget = widgets.openPicker,
                            widget = { slot -> widgets.Slot(slot) },
                            popupWidgets = popupWidgets,
                            setupCards = {
                                SetupCardsRoute(onOpenSettings = { _ -> openSettings() })
                            },
                        )
                    },
                    search = { initialText, onClose, openProgress, keyboardEnabled ->
                        HomeSearchEntry(
                            initialText = initialText,
                            onClose = onClose,
                            openProgress = openProgress,
                            keyboardEnabled = keyboardEnabled,
                            onCommand = { command -> searchCommands.onCommand(command, openSettings) },
                            onAppOptions = homeSearchAppOptions(homeViewModel) { onClose(false) },
                        )
                    },
                )
            }
            widgets.Messages(Modifier.align(Alignment.BottomCenter).homeMessagePlacement())
        }
        WhatsNewAfterUpdate(isHomeCalm = rememberHomeCalm(homeViewModel, widgets)) { close ->
            CloseOnHomeButton(enabled = true, onClose = close)
            DisposableEffect(Unit) {
                newsShown = true
                onDispose { newsShown = false }
            }
        }
    }
}

@Composable
private fun HomeHeader(widgets: HomeWidgets) {
    val clockSlot = LocalGlanceHomeMenuHost.current.clockWidgetSlot
    GlanceRoute(
        clockReplacement = if (widgets.hasClockReplacement() && clockSlot != null) {
            { widgets.ClockReplacement(clockSlot) }
        } else {
            null
        },
    )
}

@Composable
private fun rememberHomeCalm(homeViewModel: HomeViewModel, widgets: HomeWidgets): () -> Boolean {
    val activity = LocalActivity.current as? HomeActivity
    return remember(homeViewModel, widgets, activity) {
        {
            val untouchedSince = activity?.lastTouchedAt ?: 0L
            val untouched = SystemClock.uptimeMillis() - untouchedSince > UNTOUCHED_MILLIS
            untouched && homeViewModel.isAtRest && !widgets.isResizing()
        }
    }
}

private const val UNTOUCHED_MILLIS = 1_500L

@Composable
private fun rememberPopupWidgets(widgets: HomeWidgets): PopupWidgets = remember(widgets) {
    PopupWidgets(
        placements = widgets.popupWidgetKeys,
        providerOwners = widgets.widgetProviderOwners,
        openPicker = widgets.openPopupPicker,
        slot = { owner -> widgets.PopupWidget(owner) },
    )
}

@Composable
private fun rememberOpenSettings(): () -> Unit {
    val context = LocalContext.current
    return remember(context) { { context.startActivity(settingsIntent(context)) } }
}

@Composable
private fun HomeSearchEntry(
    initialText: String,
    onClose: (quietly: Boolean) -> Unit,
    openProgress: () -> Float,
    keyboardEnabled: Boolean,
    onCommand: (SearchCommand) -> Unit,
    onAppOptions: (AppEntryId) -> Unit,
) {
    SearchRoute(
        onClose = { onClose(false) },
        onLeave = { onClose(true) },
        initialText = initialText,
        onCommand = onCommand,
        onOpenAppOptions = onAppOptions,
        openProgress = openProgress,
        keyboardEnabled = keyboardEnabled,
    )
}

private fun homeSearchAppOptions(
    homeViewModel: HomeViewModel,
    onClose: () -> Unit,
): (AppEntryId) -> Unit = { appId ->
    homeViewModel.onEvent(HomeEvent.AppOptionsRequestedById(appId))
    onClose()
}

private fun settingsIntent(context: Context) =
    Intent(context, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
