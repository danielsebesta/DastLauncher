package dev.sebesta.dastlauncher.feature.widgets.pin

internal interface WidgetPinAcceptor {
    fun isValid(): Boolean

    fun accept(appWidgetId: Int): Boolean
}
