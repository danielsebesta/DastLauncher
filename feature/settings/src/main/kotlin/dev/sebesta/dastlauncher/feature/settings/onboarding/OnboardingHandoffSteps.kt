package dev.sebesta.dastlauncher.feature.settings.onboarding

internal fun finishFavourites(state: OnboardingState.Handoff): OnboardingState = when (state.step) {
    OnboardingStep.PickFavourites -> leaveOnboarding(state.context)
    else -> state
}

internal fun finishImport(state: OnboardingState.Handoff): OnboardingState = when (state.step) {
    OnboardingStep.RestoreBackup -> leaveOnboarding(state.context)
    else -> state
}

internal fun cancelImport(state: OnboardingState.Handoff): OnboardingState = when (state.step) {
    OnboardingStep.RestoreBackup -> OnboardingState.Ready(state.context)
    else -> state
}

internal fun openFilePicker(state: OnboardingState.Handoff): OnboardingState = when (state.step) {
    OnboardingStep.RestoreBackup -> handoff(
        context = state.context,
        step = OnboardingStep.FilePicker,
        returnStep = OnboardingStep.RestoreBackup,
        settingsBehind = null,
        attempt = null,
    )

    else -> state
}

internal fun closeFilePicker(state: OnboardingState.Handoff): OnboardingState = when (state.step) {
    OnboardingStep.FilePicker -> followUp(state.context, OnboardingStep.RestoreBackup)
    else -> state
}

internal fun followUp(context: OnboardingContext, step: OnboardingStep): OnboardingState.Handoff = handoff(
    context = context,
    step = step,
    returnStep = OnboardingStep.Ready,
    settingsBehind = null,
    attempt = null,
)

internal fun handoff(
    context: OnboardingContext,
    step: OnboardingStep,
    returnStep: OnboardingStep,
    settingsBehind: OnboardingStep?,
    attempt: RoleAttempt?,
): OnboardingState.Handoff = OnboardingState.Handoff(
    context = context,
    step = step,
    returnStep = returnStep,
    settingsBehind = settingsBehind,
    attempt = attempt,
)
