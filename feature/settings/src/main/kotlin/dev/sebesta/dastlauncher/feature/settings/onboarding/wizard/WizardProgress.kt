package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

internal data class WizardProgress(
    val step: WizardStep = WizardStep.Welcome,
    val origin: WizardOrigin? = null,
    val decisions: Map<AccessKind, AccessDecision> = emptyMap(),
    val homeDeclines: Int = 0,
    val triesFirst: Boolean = false,
)

internal val WizardState.progress: WizardProgress
    get() = WizardProgress(step, origin, access.associate { it.kind to it.decision }, homeDeclines, triesFirst)
