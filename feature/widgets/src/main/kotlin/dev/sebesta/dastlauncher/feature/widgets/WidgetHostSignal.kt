package dev.sebesta.dastlauncher.feature.widgets

internal sealed interface WidgetHostSignal {
    data class ReplaceClock(val uuid: String, val replacesClock: Boolean) : WidgetHostSignal

    data class FillScreen(val uuid: String, val fillsScreen: Boolean) : WidgetHostSignal

    data class AddAnother(val uuid: String?) : WidgetHostSignal

    data class Remove(val uuid: String) : WidgetHostSignal
}
