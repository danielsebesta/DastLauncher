package dev.sebesta.dastlauncher.feature.settings.onboarding

internal sealed interface OnboardingState {
    val context: OnboardingContext
    val step: OnboardingStep

    val stringIds: List<OnboardingStringId>
        get() = stringIdsFor(this)

    val availableCapabilities: List<HomeCapability>
        get() = capabilitiesFor(context.role.holdsHomeRole)

    data class Welcome(
        override val context: OnboardingContext,
    ) : OnboardingState {
        override val step: OnboardingStep = OnboardingStep.Welcome
    }

    data class Browsing(
        override val context: OnboardingContext,
    ) : OnboardingState {
        override val step: OnboardingStep = OnboardingStep.Browsing
    }

    data class Ready(
        override val context: OnboardingContext,
    ) : OnboardingState {
        override val step: OnboardingStep = OnboardingStep.Ready
    }

    data class Home(
        override val context: OnboardingContext,
    ) : OnboardingState {
        override val step: OnboardingStep = OnboardingStep.Home
    }

    data class Settings(
        override val context: OnboardingContext,
        val behind: OnboardingStep,
    ) : OnboardingState {
        override val step: OnboardingStep = OnboardingStep.Settings
    }

    /** A step the host completes, then reports back. [returnStep] is the screen underneath. */
    data class Handoff(
        override val context: OnboardingContext,
        override val step: OnboardingStep,
        val returnStep: OnboardingStep,
        val settingsBehind: OnboardingStep? = null,
        val attempt: RoleAttempt? = null,
    ) : OnboardingState
}
