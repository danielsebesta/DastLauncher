package dev.sebesta.dastlauncher.data.widgets

enum class WidgetRecovery(
    val title: String?,
    val actions: List<WidgetRecoveryAction>,
) {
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

    Updating(title = "Updating widget…", actions = emptyList()),

    AwaitConfiguration(title = null, actions = emptyList()),

    SweepInterruptedBinding(title = null, actions = emptyList()),

    SilentRebind(title = null, actions = emptyList()),

    Excluded(title = null, actions = emptyList()),
}
