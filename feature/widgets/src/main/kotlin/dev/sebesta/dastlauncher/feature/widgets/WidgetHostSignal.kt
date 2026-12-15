package dev.sebesta.dastlauncher.feature.widgets

/**
 * Something the home shell has to finish. The widgets module persists fill screen and replace clock, opens the
 * picker and removes the placement itself; the signals let the host mirror what changed.
 */
internal sealed interface WidgetHostSignal {
    data class ReplaceClock(val uuid: String, val replacesClock: Boolean) : WidgetHostSignal

    data class FillScreen(val uuid: String, val fillsScreen: Boolean) : WidgetHostSignal

    data class AddAnother(val uuid: String?) : WidgetHostSignal

    data class Remove(val uuid: String) : WidgetHostSignal
}
