package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

internal object WizardFlow {
    fun on(state: WizardState, event: WizardEvent): WizardState = when (event) {
        WizardEvent.Continued -> next(state)

        WizardEvent.WentBack -> previous(state)

        is WizardEvent.OriginChosen -> state.copy(origin = event.origin)

        WizardEvent.BackupRestored ->
            if (state.step == WizardStep.Origin) next(state.copy(origin = WizardOrigin.Restored)) else state

        is WizardEvent.HomeChecked -> homeChecked(state, event.isHomeApp)

        WizardEvent.HomeDeclined -> state.copy(homeDeclines = state.homeDeclines + 1)

        WizardEvent.HomePutOff -> if (state.step == WizardStep.HomeApp) next(state.copy(triesFirst = true)) else state

        is WizardEvent.AccessChecked -> state.withAccess { it.copy(granted = it.kind in event.granted) }

        is WizardEvent.AccessWanted -> state.withAccess(event.kind) {
            it.copy(decision = AccessDecision.Wanted, attempts = it.attempts + 1)
        }

        is WizardEvent.AccessRefused -> state.withAccess(event.kind) {
            it.copy(granted = false, asksInSettings = event.asksInSettings)
        }

        is WizardEvent.AccessPutOff -> state.withAccess(event.kind) { it.copy(decision = AccessDecision.NotNow) }
    }

    private fun next(state: WizardState): WizardState {
        if (!state.canContinue || state.isLast) return state
        return state.copy(step = state.steps[state.position + 1])
    }

    private fun previous(state: WizardState): WizardState =
        state.copy(step = state.steps[(state.position - 1).coerceAtLeast(0)])

    private fun homeChecked(state: WizardState, isHomeApp: Boolean): WizardState {
        val lost = !isHomeApp && !state.revisit && !state.triesFirst && state.step > WizardStep.HomeApp
        return state.copy(
            isHomeApp = isHomeApp,
            step = if (lost) WizardStep.HomeApp else state.step,
            homeDeclines = if (isHomeApp) 0 else state.homeDeclines,
            triesFirst = state.triesFirst && !isHomeApp,
        )
    }

    private fun WizardState.withAccess(kind: AccessKind, change: (AccessState) -> AccessState): WizardState =
        withAccess { if (it.kind == kind) change(it) else it }

    private fun WizardState.withAccess(change: (AccessState) -> AccessState): WizardState =
        copy(access = access.map(change))
}
