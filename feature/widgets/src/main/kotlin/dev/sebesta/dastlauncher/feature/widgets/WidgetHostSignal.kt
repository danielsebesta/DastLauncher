package dev.sebesta.dastlauncher.feature.widgets

/**
 * Something the home shell has to finish. The widgets module persists fill screen, opens the picker and removes the
 * placement itself; replace clock has nowhere to land until home replaces the glance clock.
 */
internal sealed interface WidgetHostSignal {
    data class ReplaceClock(val uuid: String) : WidgetHostSignal

    data class FillScreen(val uuid: String, val fillsScreen: Boolean) : WidgetHostSignal

    data class AddAnother(val uuid: String?) : WidgetHostSignal

    data class Remove(val uuid: String) : WidgetHostSignal
}
