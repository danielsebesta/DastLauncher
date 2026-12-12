package dev.sebesta.dastlauncher.core.widgets

/** What the caller knows about binding, without this module allocating or hosting a widget id. */
enum class WidgetBindingState {
    /** Bind finished and provider info is available. */
    Finished,

    /** Configuration started and has not returned a result. */
    Interrupted,

    /** A saved id no longer resolves, but the provider component is still installed. */
    Stale,

    /** No device widget id. Restored placements start here. */
    Unbound,
}
