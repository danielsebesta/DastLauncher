package dev.sebesta.dastlauncher.data.widgets

/**
 * The slot recovery, plus whether a paused work profile covers that slot.
 * The overlay is separate: the widget stays underneath, and touches go to "Turn on" rather than the widget.
 */
data class WidgetRecoveryDecision(
    val recovery: WidgetRecovery,
    val workProfilePaused: Boolean,
) {
    companion object {
        fun from(record: SavedWidgetRecord, observation: WidgetObservation): WidgetRecoveryDecision {
            val recovery = recoveryFor(record, observation)
            val workProfilePaused = record.profileKind == WidgetProfileKind.Work && observation.workProfilePaused
            return WidgetRecoveryDecision(
                recovery = recovery,
                workProfilePaused = workProfilePaused,
            )
        }

        private fun recoveryFor(record: SavedWidgetRecord, observation: WidgetObservation): WidgetRecovery = when {
            record.profileKind == WidgetProfileKind.PrivateSpace -> WidgetRecovery.Excluded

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
}
