package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.settings.with
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The Dast Button's own events (parity L7, X5): the torch, a refused system app, a shortcut and the chooser, whose
 * pick is written as the tap action at once. Every other action of the button is an existing home event. Its state
 * lives in home's local state through [change].
 */
internal class DastButtonCoordinator(
    private val device: DastButtonDevice,
    private val settings: SettingsRepository,
    private val shortcuts: ShortcutRepository,
    private val entries: () -> List<AppEntry>,
    private val scope: CoroutineScope,
    private val current: () -> DastLocal,
    private val change: ((DastLocal) -> DastLocal) -> Unit,
    private val host: Host,
) {
    /** What the coordinator asks of home: a notice, an app launch, closing the other sheets, breaking the settle. */
    interface Host {
        fun showMessage(message: HomeMessage)

        fun launch(app: AppEntry)

        fun closeOtherSheets()

        fun unsettle()
    }

    /** Follows the torch for as long as home lives, and reads what the device can run. */
    fun start() {
        scope.launch { device.torch.collect { torch -> change { it.copy(torch = torch) } } }
        refresh()
    }

    /** The lock service or a default app may have changed while home was away. */
    fun refresh() = change { it.copy(capabilities = device.capabilities()) }

    /** True when [event] was the Dast Button's own; home's other handlers then leave it alone. */
    fun onEvent(event: HomeEvent): Boolean {
        when (event) {
            HomeEvent.FlashlightRequested ->
                if (!device.setTorch(!current().torch.on)) host.showMessage(HomeMessage.FlashlightUnavailable)

            HomeEvent.SystemAppUnavailable -> host.showMessage(HomeMessage.SystemAppUnavailable)

            is HomeEvent.DastShortcutRequested -> runShortcut(event)

            HomeEvent.DastButtonChooserRequested -> {
                host.closeOtherSheets()
                change { it.copy(chooserOpen = true) }
            }

            HomeEvent.DastButtonChooserDismissed -> {
                host.unsettle()
                change { it.copy(chooserOpen = false) }
            }

            is HomeEvent.DastButtonTapChosen -> chooseTap(event.action)

            else -> return false
        }
        return true
    }

    private fun runShortcut(event: HomeEvent.DastShortcutRequested) {
        val app = appOf(event.action, entries()) ?: return host.showMessage(HomeMessage.SystemAppUnavailable)
        // A shortcut the app withdrew or disabled still leaves its app to open.
        if (!shortcuts.start(app.id, event.action.shortcutId)) host.launch(app)
    }

    private fun chooseTap(action: DastButtonAction) {
        host.unsettle()
        change { it.copy(chooserOpen = false) }
        scope.launch {
            val button = settings.home.first().dastButton
            settings.setDastButton(button.with(DastButtonSlot.Tap, action))
        }
    }
}
