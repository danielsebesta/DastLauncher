package dev.sebesta.dastlauncher.data.widgets

enum class WidgetRecovery(val actions: List<WidgetRecoveryAction>) {
    Show(actions = emptyList()),

    SetUp(actions = listOf(WidgetRecoveryAction.SetUp, WidgetRecoveryAction.Remove)),

    AppNotInstalled(actions = listOf(WidgetRecoveryAction.Remove)),

    WidgetUnavailable(actions = listOf(WidgetRecoveryAction.Replace, WidgetRecoveryAction.Remove)),

    CouldNotLoad(actions = listOf(WidgetRecoveryAction.Reload, WidgetRecoveryAction.Remove)),

    Updating(actions = emptyList()),

    AwaitConfiguration(actions = emptyList()),

    SweepInterruptedBinding(actions = emptyList()),

    SilentRebind(actions = emptyList()),

    Excluded(actions = emptyList()),
}
