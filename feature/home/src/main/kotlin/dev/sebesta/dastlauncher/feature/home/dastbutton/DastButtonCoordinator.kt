package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
    interface Host {
        fun showMessage(message: HomeMessage)

        fun launch(app: AppEntry)

        fun closeOtherSheets()

        fun unsettle()
    }

    fun start() {
        scope.launch { device.torch.collect { torch -> change { it.copy(torch = torch) } } }
        refresh()
    }

    fun refresh() = change { it.copy(capabilities = device.capabilities()) }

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

            is HomeEvent.DastButtonPicked -> choose(event.slot, event.action)

            else -> return false
        }
        return true
    }

    private fun runShortcut(event: HomeEvent.DastShortcutRequested) {
        val app = appOf(event.action, entries()) ?: return host.showMessage(HomeMessage.SystemAppUnavailable)
        if (!shortcuts.start(app.id, event.action.shortcutId)) host.launch(app)
    }

    private fun choose(slot: DastButtonSlot, action: DastButtonAction) {
        host.unsettle()
        change { it.copy(chooserOpen = false) }
        scope.launch {
            val button = settings.home.first().dastButton
            button.picked(slot, action)?.let { settings.setDastButton(it) }
        }
    }
}
