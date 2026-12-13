package dev.sebesta.dastlauncher.feature.settings.onboarding

internal fun launcherIcon(state: OnboardingState): OnboardingState = when {
    state.context.role.onboardingFinished -> settingsState(
        context = state.context,
        behind = if (state.context.role.holdsHomeRole) OnboardingStep.Home else OnboardingStep.Browsing,
    )

    state.context.role.holdsHomeRole -> readyState(state.context)

    else -> OnboardingState.Welcome(
        state.context.copy(
            settingsPlace = SettingsPlace.Root,
            notHomeCardVisible = false,
            discardTransferredData = false,
        ),
    )
}

internal fun openSettings(state: OnboardingState, route: SettingsRoute): OnboardingState = when (route) {
    SettingsRoute.AppListRow,
    SettingsRoute.SearchResult,
    SettingsRoute.Gear,
    SettingsRoute.HomeMenu,
    -> settingsDestination(state)
}

internal fun settingsDestination(state: OnboardingState): OnboardingState = when {
    state is OnboardingState.Handoff && state.step.keepsPlaceOnHome() -> state
    state is OnboardingState.Settings -> state.copy(context = state.context.copy(settingsPlace = SettingsPlace.Root))
    else -> settingsState(state.context, state.step)
}

internal fun homeFromSettings(state: OnboardingState.Settings): OnboardingState {
    val context = state.context.copy(settingsPlace = SettingsPlace.Root)
    val onboardingOpen = state.behind == OnboardingStep.Ready ||
        state.behind == OnboardingStep.PickFavourites ||
        state.behind == OnboardingStep.RestoreBackup
    return when {
        onboardingOpen -> leaveOnboarding(context)
        context.role.holdsHomeRole && !context.role.onboardingFinished -> readyState(context)
        context.role.holdsHomeRole -> homeState(context)
        state.behind == OnboardingStep.Browsing -> browsingState(context, cardVisible = context.notHomeCardVisible)
        else -> browsingState(context, cardVisible = true)
    }
}

internal fun homeFromHandoff(state: OnboardingState.Handoff): OnboardingState = when {
    state.step.keepsPlaceOnHome() -> state
    else -> leaveOnboarding(state.context)
}

internal fun leaveOnboarding(context: OnboardingContext): OnboardingState {
    val finished = context.withRole(onboardingFinished = true).copy(
        settingsPlace = SettingsPlace.Root,
        discardTransferredData = false,
    )
    return if (finished.role.holdsHomeRole) homeState(finished) else browsingState(finished, cardVisible = true)
}

internal fun openHomeScreenApp(state: OnboardingState.Settings): OnboardingState = handoff(
    context = state.context.copy(settingsPlace = SettingsPlace.Home),
    step = OnboardingStep.DefaultHomeApp,
    returnStep = OnboardingStep.Settings,
    settingsBehind = state.behind,
    attempt = RoleAttempt.HomeScreenApp,
)
