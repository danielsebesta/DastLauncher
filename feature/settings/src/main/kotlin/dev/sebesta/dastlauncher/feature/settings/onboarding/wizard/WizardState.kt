package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

import androidx.compose.runtime.Immutable

@Immutable
internal data class WizardState(
    val step: WizardStep = WizardStep.Welcome,
    val origin: WizardOrigin? = null,
    val isHomeApp: Boolean = false,
    val homeDeclines: Int = 0,
    val access: List<AccessState> = emptyList(),
    val revisit: Boolean = false,
    val triesFirst: Boolean = false,
) {
    val steps: List<WizardStep>
        get() = WizardStep.entries.filter { step ->
            when (step) {
                WizardStep.Look -> origin != WizardOrigin.Restored

                WizardStep.Favourites ->
                    origin != WizardOrigin.Restored &&
                        (!revisit || origin == WizardOrigin.OtherLauncher)

                else -> true
            }
        }

    val position: Int get() = steps.indexOf(step).coerceAtLeast(0)

    val undecided: Int get() = access.count { !it.settled }

    val isLast: Boolean get() = position == steps.lastIndex

    val opensHomeSettings: Boolean get() = homeDeclines >= DECLINES_BEFORE_SETTINGS

    val canContinue: Boolean
        get() = when (step) {
            WizardStep.Origin -> origin != null
            WizardStep.HomeApp -> isHomeApp || revisit || triesFirst
            WizardStep.Access -> access.all { it.settled }
            else -> true
        }

    private companion object {
        const val DECLINES_BEFORE_SETTINGS = 2
    }
}
