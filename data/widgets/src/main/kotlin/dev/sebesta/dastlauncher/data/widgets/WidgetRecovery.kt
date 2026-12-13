package dev.sebesta.dastlauncher.data.widgets

/**
 * The recovery named by the widgets spec.
 * [title] is that name for a placeholder card. The app maps it to a string resource.
 */
enum class WidgetRecovery(
    val title: String?,
    val actions: List<WidgetRecoveryAction>,
) {
    /**
     * The hosted widget can render.
     * A force-stopped provider stays here: the platform draws that disabled state, and it is not an uninstall.
     */
    Show(title = null, actions = emptyList()),

    SetUp(
        title = "Set up",
        actions = listOf(WidgetRecoveryAction.SetUp, WidgetRecoveryAction.Remove),
    ),

    AppNotInstalled(
        title = "App not installed",
        actions = listOf(WidgetRecoveryAction.Remove),
    ),

    WidgetUnavailable(
        title = "Widget unavailable",
        actions = listOf(WidgetRecoveryAction.Replace, WidgetRecoveryAction.Remove),
    ),

    CouldNotLoad(
        title = "Widget couldn't load",
        actions = listOf(WidgetRecoveryAction.Reload, WidgetRecoveryAction.Remove),
    ),

    /** The provider package is mid-update, so the slot stays and the view is recreated when the update finishes. */
    Updating(title = "Updating widget…", actions = emptyList()),

    /** Pending configuration can still receive the activity result, including after process death. */
    AwaitConfiguration(title = null, actions = emptyList()),

    /** Cold start found an interrupted configuration with no result coming, so the pending row is removed. */
    SweepInterruptedBinding(title = null, actions = emptyList()),

    /**
     * The stale id can be replaced without a consent dialog or a mandatory configure step.
     * The caller stores the new id; this record never holds one.
     */
    SilentRebind(title = null, actions = emptyList()),

    /** Private Space is not placed, restored, or shown. */
    Excluded(title = null, actions = emptyList()),
}
