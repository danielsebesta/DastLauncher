package dev.sebesta.dastlauncher.data.widgets

enum class WidgetRecovery(
    val hasCard: Boolean,
    val actions: List<WidgetRecoveryAction>,
) {
    Show(hasCard = false, actions = emptyList()),

    SetUp(
        hasCard = true,
        actions = listOf(WidgetRecoveryAction.SetUp, WidgetRecoveryAction.Remove),
    ),

    AppNotInstalled(
        hasCard = true,
        actions = listOf(WidgetRecoveryAction.Remove),
    ),

    WidgetUnavailable(
        hasCard = true,
        actions = listOf(WidgetRecoveryAction.Replace, WidgetRecoveryAction.Remove),
    ),

    CouldNotLoad(
        hasCard = true,
        actions = listOf(WidgetRecoveryAction.Reload, WidgetRecoveryAction.Remove),
    ),

    Updating(hasCard = true, actions = emptyList()),

    AwaitConfiguration(hasCard = false, actions = emptyList()),

    SweepInterruptedBinding(hasCard = false, actions = emptyList()),

    SilentRebind(hasCard = false, actions = emptyList()),

    Excluded(hasCard = false, actions = emptyList()),
}
