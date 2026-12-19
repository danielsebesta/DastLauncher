package dev.sebesta.dastlauncher.data.widgets

data class WidgetObservation(
    val providerInstalled: Boolean,
    val binding: WidgetBindingState,
    val providerCrashed: Boolean = false,
    val providerUpdating: Boolean = false,
    val workProfilePaused: Boolean = false,
    val rebindAllowed: Boolean? = null,
    val configurationRequired: Boolean = false,
    val configurationAbandoned: Boolean = false,
)
