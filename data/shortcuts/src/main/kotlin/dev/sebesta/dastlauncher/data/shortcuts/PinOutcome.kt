package dev.sebesta.dastlauncher.data.shortcuts

sealed interface PinOutcome {
    data object ShortcutAdded : PinOutcome

    data object WidgetAdded : PinOutcome

    data class WidgetNeedsConfiguration(val appWidgetId: Int) : PinOutcome

    data object NotAdded : PinOutcome
}
