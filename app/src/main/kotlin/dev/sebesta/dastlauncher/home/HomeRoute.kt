package dev.sebesta.dastlauncher.home

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.SettingsActivity
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.feature.glance.GlanceRoute
import dev.sebesta.dastlauncher.feature.glance.LocalGlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeViewModel
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.search.SearchRoute
import dev.sebesta.dastlauncher.feature.settings.onboarding.ui.SetupCardsRoute
import dev.sebesta.dastlauncher.feature.widgets.rememberHomeWidgets
import dev.sebesta.dastlauncher.icons.ProvideLauncherIcons
import dev.sebesta.dastlauncher.feature.home.HomeRoute as FeatureHomeRoute

/**
 * The home surface with the icon loader every row draws with, and search above it. It shows whether or not
 * DastLauncher holds the home role; the role only changes what home offers (onboarding spec rules 5, 9 and 10).
 */
@Composable
fun HomeRoute(
    modifier: Modifier = Modifier,
    searchCommands: SearchCommandsViewModel = hiltViewModel(),
    homeViewModel: HomeViewModel = hiltViewModel(),
) {
    val openSettings = rememberOpenSettings()
    ProvideLauncherIcons {
        // The host signals are advisory mirrors: the placement flags drive the header swap and the fill overlay.
        val widgets = rememberHomeWidgets(
            onReplaceClock = { _, _ -> },
            onFillScreen = { _, _ -> },
            onAddAnother = {},
            onRemove = {},
        )
        // The widgets inside the app sheet, the row popup and the folder sheet (parity W7 and W8).
        val popupWidgets = remember(widgets) {
            PopupWidgets(
                placements = widgets.popupWidgetKeys,
                providerOwners = widgets.widgetProviderOwners,
                openPicker = widgets.openPopupPicker,
                slot = { owner -> widgets.PopupWidget(owner) },
            )
        }
        val fillingWidget = widgets.fillingWidget()
        // A Home press while a widget covers the screen leaves it, like it closes search (gestures rule 13).
        CloseOnHomeButton(enabled = fillingWidget != null) { widgets.exitFillScreen() }
        Box(modifier.fillMaxSize()) {
            HomeWithSearch(
                home = { onOpenSearch, covered, homeModifier ->
                    FeatureHomeRoute(
                        onOpenSearch = { onOpenSearch("") },
                        onOpenSettings = openSettings,
                        modifier = homeModifier,
                        covered = covered || fillingWidget != null,
                        header = {
                            val clockSlot = LocalGlanceHomeMenuHost.current.clockWidgetSlot
                            GlanceRoute(
                                clockReplacement = if (widgets.hasClockReplacement() && clockSlot != null) {
                                    { widgets.ClockReplacement(clockSlot) }
                                } else {
                                    null
                                },
                            )
                        },
                        onAddWidget = widgets.openPicker,
                        widget = { slot -> widgets.Slot(slot) },
                        popupWidgets = popupWidgets,
                        setupCards = {
                            SetupCardsRoute(onOpenSettings = { _ -> openSettings() })
                        },
                    )
                },
                search = { initialText, onClose, blurred, scrimProgress ->
                    HomeSearchEntry(
                        initialText = initialText,
                        onClose = onClose,
                        blurred = blurred,
                        scrimProgress = scrimProgress,
                        onCommand = { command -> searchCommands.onCommand(command, openSettings) },
                        onAppOptions = homeSearchAppOptions(homeViewModel, onClose),
                    )
                },
            )
            widgets.Messages(Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
        }
    }
}

@Composable
private fun rememberOpenSettings(): () -> Unit {
    val context = LocalContext.current
    return remember(context) { { context.startActivity(settingsIntent(context)) } }
}

/** Search above home; a confirmed slash command runs through [onCommand] (parity S12). */
@Composable
private fun HomeSearchEntry(
    initialText: String,
    onClose: () -> Unit,
    blurred: Boolean,
    scrimProgress: () -> Float,
    onCommand: (SearchCommand) -> Unit,
    onAppOptions: (AppEntryId) -> Unit,
) {
    SearchRoute(
        onClose = onClose,
        initialText = initialText,
        onCommand = onCommand,
        onOpenAppOptions = onAppOptions,
        blurred = blurred,
        scrimProgress = scrimProgress,
    )
}

private fun homeSearchAppOptions(
    homeViewModel: HomeViewModel,
    onClose: () -> Unit,
): (AppEntryId) -> Unit = { appId ->
    homeViewModel.onEvent(HomeEvent.AppOptionsRequestedById(appId))
    onClose()
}

/** Settings run in a task of their own, so they stay in Recents and reopen where they were left (spec rule 14). */
private fun settingsIntent(context: Context) =
    Intent(context, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
