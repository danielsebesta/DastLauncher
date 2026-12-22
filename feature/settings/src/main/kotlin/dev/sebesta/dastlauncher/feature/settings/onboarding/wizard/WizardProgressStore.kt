package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

internal interface WizardProgressStore {
    fun read(): WizardProgress

    fun write(progress: WizardProgress)

    fun clear()
}
