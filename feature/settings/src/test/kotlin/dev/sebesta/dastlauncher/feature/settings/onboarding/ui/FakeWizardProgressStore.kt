package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgress
import dev.sebesta.dastlauncher.feature.settings.onboarding.wizard.WizardProgressStore

internal class FakeWizardProgressStore(var saved: WizardProgress = WizardProgress()) : WizardProgressStore {
    override fun read(): WizardProgress = saved

    override fun write(progress: WizardProgress) {
        saved = progress
    }

    override fun clear() {
        saved = WizardProgress()
    }
}
