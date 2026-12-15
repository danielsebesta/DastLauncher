package dev.sebesta.dastlauncher.feature.widgets.pin

/**
 * The system's `PinItemRequest` is final, so this is the seam the widget pin tests replace: the two calls the
 * launcher makes on it.
 */
internal interface WidgetPinAcceptor {
    fun isValid(): Boolean

    /** Accepts the request for [appWidgetId]; false when the system refused it or the request lapsed. */
    fun accept(appWidgetId: Int): Boolean
}
