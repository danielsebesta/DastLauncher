package dev.sebesta.dastlauncher.data.widgets

/**
 * Facts the caller already learned from the platform.
 * This module does not query packages or bind widgets; it only names the recovery those facts imply.
 */
data class WidgetObservation(
    val providerInstalled: Boolean,
    val binding: WidgetBindingState,
    val providerCrashed: Boolean = false,
    val providerUpdating: Boolean = false,
    val workProfilePaused: Boolean = false,
    /**
     * `bindAppWidgetIdIfAllowed` for a [WidgetBindingState.Stale] id.
     * Silent rebind happens only when this is true and configuration is not required.
     * A missing result stays on "Set up" so a widget is never bound without consent.
     */
    val rebindAllowed: Boolean? = null,
    /** The provider still requires configuration after a rebind. */
    val configurationRequired: Boolean = false,
    /**
     * An interrupted configuration whose activity result is not coming (cold start after the user left).
     * The pending row is swept. While a result can still arrive, the row stays.
     */
    val configurationAbandoned: Boolean = false,
)
