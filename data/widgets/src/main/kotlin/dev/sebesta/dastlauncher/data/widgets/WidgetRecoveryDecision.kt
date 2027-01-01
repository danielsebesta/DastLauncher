package dev.sebesta.dastlauncher.data.widgets

object WidgetRecoveryDecision {
    fun of(profile: WidgetProfileKind, observation: WidgetObservation): WidgetRecovery = when {
        profile == WidgetProfileKind.PrivateSpace -> WidgetRecovery.Excluded

        observation.binding == WidgetBindingState.Interrupted -> interrupted(observation)

        observation.providerUpdating && observation.binding != WidgetBindingState.Unbound ->
            WidgetRecovery.Updating

        !observation.providerInstalled -> missingProvider(observation)

        observation.binding == WidgetBindingState.Stale -> stale(observation)

        observation.binding == WidgetBindingState.Unbound -> WidgetRecovery.SetUp

        observation.providerCrashed -> WidgetRecovery.CouldNotLoad

        else -> WidgetRecovery.Show
    }

    private fun interrupted(observation: WidgetObservation): WidgetRecovery =
        if (observation.configurationAbandoned) {
            WidgetRecovery.SweepInterruptedBinding
        } else {
            WidgetRecovery.AwaitConfiguration
        }

    private fun missingProvider(observation: WidgetObservation): WidgetRecovery =
        if (observation.binding == WidgetBindingState.Unbound) {
            WidgetRecovery.AppNotInstalled
        } else {
            WidgetRecovery.WidgetUnavailable
        }

    private fun stale(observation: WidgetObservation): WidgetRecovery =
        if (observation.rebindAllowed == true && !observation.configurationRequired) {
            WidgetRecovery.SilentRebind
        } else {
            WidgetRecovery.SetUp
        }
}
