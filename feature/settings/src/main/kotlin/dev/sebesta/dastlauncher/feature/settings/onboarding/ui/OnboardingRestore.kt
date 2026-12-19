package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep

internal class OnboardingRestore(
    private val send: (BackupEvent) -> Unit,
    private val onEvent: (OnboardingEvent) -> Unit,
) {
    fun requested() {
        onEvent(OnboardingEvent.RestoreRequested)
    }

    fun answered(event: BackupEvent) {
        send(event)
        if (event.endsWithoutWriting) onEvent(OnboardingEvent.RestoreStopped)
    }

    fun reached(step: BackupStep) {
        if (step !is BackupStep.Done) return
        send(BackupEvent.Dismissed)
        onEvent(OnboardingEvent.RestoreFinished)
    }
}

private val BackupEvent.endsWithoutWriting: Boolean
    get() = this == BackupEvent.ImportCancelled ||
        this == BackupEvent.ImportPasswordCancelled ||
        this == BackupEvent.RestoreCancelled ||
        this == BackupEvent.Dismissed ||
        this == BackupEvent.PickerMissing
