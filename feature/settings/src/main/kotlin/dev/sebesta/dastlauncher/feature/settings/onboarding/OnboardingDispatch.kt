package dev.sebesta.dastlauncher.feature.settings.onboarding

internal fun dispatch(state: OnboardingState, event: OnboardingEvent): OnboardingState = when (state) {
    is OnboardingState.Welcome -> onWelcome(state, event)
    is OnboardingState.Browsing -> onBrowsing(state, event)
    is OnboardingState.Ready -> onReady(state, event)
    is OnboardingState.Home -> state
    is OnboardingState.Settings -> onSettings(state, event)
    is OnboardingState.Handoff -> onHandoff(state, event)
}

internal fun onWelcome(state: OnboardingState.Welcome, event: OnboardingEvent): OnboardingState = when (event) {
    is OnboardingEvent.ChooseThumbSide -> state.withThumb(event.side)
    is OnboardingEvent.SetAsHome -> requestRole(state, event.roleDialogAvailable)
    OnboardingEvent.LookAroundFirst, OnboardingEvent.HomePressed -> browsingState(state.context, cardVisible = true)
    else -> state
}

internal fun onBrowsing(state: OnboardingState.Browsing, event: OnboardingEvent): OnboardingState = when (event) {
    is OnboardingEvent.SetAsHome -> requestRole(state, event.roleDialogAvailable)
    OnboardingEvent.NotNow -> state.copy(context = state.context.copy(notHomeCardVisible = false))
    else -> state
}

internal fun onReady(state: OnboardingState.Ready, event: OnboardingEvent): OnboardingState = when (event) {
    OnboardingEvent.PickFavourites -> followUp(state.context, OnboardingStep.PickFavourites)
    OnboardingEvent.RestoreFromBackup -> followUp(state.context, OnboardingStep.RestoreBackup)
    OnboardingEvent.StartEmpty, OnboardingEvent.HomePressed -> leaveOnboarding(state.context)
    else -> state
}

internal fun onSettings(state: OnboardingState.Settings, event: OnboardingEvent): OnboardingState = when (event) {
    OnboardingEvent.OpenHomeScreenApp -> openHomeScreenApp(state)
    OnboardingEvent.HomePressed -> homeFromSettings(state)
    is OnboardingEvent.SetAsHome -> requestRole(state, event.roleDialogAvailable)
    else -> state
}

internal fun onHandoff(state: OnboardingState.Handoff, event: OnboardingEvent): OnboardingState = when (event) {
    is OnboardingEvent.HomeRoleRequestReturned -> returnedRole(state, event.holdsHomeRole)
    is OnboardingEvent.DefaultHomeAppReturned -> returnedDefaultHome(state, event.holdsHomeRole)
    OnboardingEvent.HomePressed -> homeFromHandoff(state)
    OnboardingEvent.FavouritesFinished -> finishFavourites(state)
    OnboardingEvent.ImportFinished -> finishImport(state)
    OnboardingEvent.ImportCancelled -> cancelImport(state)
    OnboardingEvent.OpenFilePicker -> openFilePicker(state)
    OnboardingEvent.FilePickerFinished -> closeFilePicker(state)
    else -> state
}

internal fun resumed(state: OnboardingState, holdsHomeRole: Boolean): OnboardingState = when {
    state is OnboardingState.Handoff && state.step.keepsPlaceOnHome() -> state
    holdsHomeRole == state.context.role.holdsHomeRole -> state
    holdsHomeRole -> gained(state)
    else -> lost(state)
}

internal fun gained(state: OnboardingState): OnboardingState {
    val context = state.context.withRole(holdsHomeRole = true)
    return when (state) {
        is OnboardingState.Settings -> state.copy(context = context)
        is OnboardingState.Handoff -> state.copy(context = context)
        else -> if (context.role.onboardingFinished) homeState(context) else readyState(context)
    }
}

internal fun lost(state: OnboardingState): OnboardingState {
    val context = state.context.withRole(holdsHomeRole = false)
    return when (state) {
        is OnboardingState.Welcome -> state.copy(context = context)
        is OnboardingState.Settings -> state.copy(context = context)
        else -> browsingState(context, cardVisible = true)
    }
}
