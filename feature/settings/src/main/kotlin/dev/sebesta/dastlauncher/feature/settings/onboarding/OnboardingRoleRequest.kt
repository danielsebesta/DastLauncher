package dev.sebesta.dastlauncher.feature.settings.onboarding

/** After this many declined role dialogs in a row, the system may stop showing the dialog. */
private const val HOME_ROLE_DIALOG_DECLINE_LIMIT = 2

internal fun requestRole(state: OnboardingState, roleDialogAvailable: Boolean): OnboardingState = when {
    state.context.role.holdsHomeRole -> state

    else -> handoff(
        context = state.context,
        step = if (roleDialogAvailable && state.context.role.consecutiveDeclines < HOME_ROLE_DIALOG_DECLINE_LIMIT) {
            OnboardingStep.HomeRoleRequest
        } else {
            OnboardingStep.DefaultHomeApp
        },
        returnStep = state.step,
        settingsBehind = (state as? OnboardingState.Settings)?.behind,
        attempt = RoleAttempt.SetAsHome,
    )
}

internal fun returnedRole(state: OnboardingState.Handoff, holdsHomeRole: Boolean): OnboardingState = when {
    state.step != OnboardingStep.HomeRoleRequest -> state
    holdsHomeRole -> grantedSetAsHome(state)
    else -> declined(state)
}

internal fun returnedDefaultHome(state: OnboardingState.Handoff, holdsHomeRole: Boolean): OnboardingState = when {
    state.step != OnboardingStep.DefaultHomeApp -> state

    !holdsHomeRole -> restore(state, state.context.withRole(holdsHomeRole = false))

    state.attempt == RoleAttempt.HomeScreenApp -> OnboardingState.Settings(
        context = state.context.withRole(
            holdsHomeRole = true,
            consecutiveDeclines = 0,
            laterFromSettings = false,
        ),
        behind = state.settingsBehind ?: fallbackBehind(state.context),
    )

    else -> grantedSetAsHome(state)
}

internal fun grantedSetAsHome(state: OnboardingState.Handoff): OnboardingState {
    val context = state.context.withRole(
        holdsHomeRole = true,
        consecutiveDeclines = 0,
        laterFromSettings = false,
    ).copy(notHomeCardVisible = false)
    return when {
        !context.role.onboardingFinished -> readyState(context)

        state.returnStep == OnboardingStep.Settings -> OnboardingState.Settings(
            context = context,
            behind = state.settingsBehind ?: fallbackBehind(context),
        )

        else -> homeState(context)
    }
}

internal fun declined(state: OnboardingState.Handoff): OnboardingState = restore(
    state = state,
    context = state.context.withRole(
        holdsHomeRole = false,
        consecutiveDeclines = state.context.role.consecutiveDeclines + 1,
        laterFromSettings = true,
    ),
)

internal fun restore(state: OnboardingState.Handoff, context: OnboardingContext): OnboardingState =
    restoreStep(state.returnStep, context, state.settingsBehind)

internal fun restoreStep(
    step: OnboardingStep,
    context: OnboardingContext,
    settingsBehind: OnboardingStep?,
): OnboardingState = when (step) {
    OnboardingStep.Welcome -> OnboardingState.Welcome(context)

    OnboardingStep.Browsing -> OnboardingState.Browsing(context)

    OnboardingStep.Ready -> OnboardingState.Ready(context)

    OnboardingStep.Home -> OnboardingState.Home(context)

    OnboardingStep.Settings -> OnboardingState.Settings(
        context = context,
        behind = settingsBehind ?: fallbackBehind(context),
    )

    OnboardingStep.PickFavourites -> followUp(context, OnboardingStep.PickFavourites)

    OnboardingStep.RestoreBackup -> followUp(context, OnboardingStep.RestoreBackup)

    OnboardingStep.HomeRoleRequest,
    OnboardingStep.DefaultHomeApp,
    OnboardingStep.FilePicker,
    -> error("Handoff cannot resume on $step")
}
