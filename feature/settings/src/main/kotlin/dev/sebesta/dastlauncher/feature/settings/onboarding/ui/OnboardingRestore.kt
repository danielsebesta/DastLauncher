package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep

/**
 * "Restore from backup" on the welcome screen: the backup page's own state machine (settings spec rules 51 to 62)
 * run over the first run, so the picker, the password step, the refusal, the confirmation and the apply are the same
 * code the Backup and reset page uses.
 *
 * Only the ending changes. A written file ends the first run and home follows; a cancelled picker, a dismissed
 * refusal, a cancelled confirmation or a failed write leaves the welcome screen up with a line saying nothing was
 * restored.
 *
 * @param send the answers, handed to that state machine.
 * @param onEvent the first run, told what the import answered.
 */
internal class OnboardingRestore(
    private val send: (BackupEvent) -> Unit,
    private val onEvent: (OnboardingEvent) -> Unit,
) {
    /** The button: the first run waits for the file, and the host opens the system's open-document picker. */
    fun requested() {
        onEvent(OnboardingEvent.RestoreRequested)
    }

    /** An answer from the picker or from a dialog the flow drew; the ones that end it leave the welcome line. */
    fun answered(event: BackupEvent) {
        send(event)
        if (event.endsWithoutWriting) onEvent(OnboardingEvent.RestoreStopped)
    }

    /** The step the flow reached: a written plan ends the first run, and the page's report is not drawn here. */
    fun reached(step: BackupStep) {
        if (step !is BackupStep.Done) return
        // The report belongs to the backup page; dropping it keeps the state machine at rest for a later visit.
        send(BackupEvent.Dismissed)
        onEvent(OnboardingEvent.RestoreFinished)
    }
}

/** The answers that end an attempt without writing anything (rules 52, 56 and 58). */
private val BackupEvent.endsWithoutWriting: Boolean
    get() = this == BackupEvent.ImportCancelled ||
        this == BackupEvent.ImportPasswordCancelled ||
        this == BackupEvent.RestoreCancelled ||
        this == BackupEvent.Dismissed ||
        this == BackupEvent.PickerMissing
