package dev.sebesta.dastlauncher.feature.settings.onboarding

import dev.sebesta.dastlauncher.core.model.ThumbSide

internal object OnboardingFlow {
    fun start(input: OnboardingInput): OnboardingState {
        val finished = input.onboardingFinished && !input.transferredDataFound
        val context = OnboardingContext(
            thumbSide = input.thumbSide,
            role = RoleProgress(
                holdsHomeRole = input.holdsHomeRole,
                onboardingFinished = finished,
            ),
            discardTransferredData = input.transferredDataFound,
        )
        return when {
            input.transferredDataFound -> OnboardingState.Ready(context)

            !finished && input.holdsHomeRole -> OnboardingState.Ready(context)

            !finished && input.entry == OnboardingEntry.LauncherIcon -> OnboardingState.Welcome(context)

            input.entry == OnboardingEntry.LauncherIcon -> settingsState(
                context = context,
                behind = if (input.holdsHomeRole) OnboardingStep.Home else OnboardingStep.Browsing,
            )

            input.holdsHomeRole -> OnboardingState.Home(context)

            else -> browsingState(context, cardVisible = true)
        }
    }

    fun on(state: OnboardingState, event: OnboardingEvent): OnboardingState = when (event) {
        is OnboardingEvent.Resumed -> resumed(state, event.holdsHomeRole)
        OnboardingEvent.OpenLauncherIcon -> launcherIcon(state)
        OnboardingEvent.SettingsReset -> state.withThumb(ThumbSide.Right)
        is OnboardingEvent.OpenSettings -> openSettings(state, event.route)
        else -> dispatch(state, event)
    }
}

internal fun OnboardingState.on(event: OnboardingEvent): OnboardingState = OnboardingFlow.on(this, event)
