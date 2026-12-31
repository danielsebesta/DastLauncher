package dev.sebesta.dastlauncher.feature.settings.onboarding.wizard

internal sealed interface WizardEvent {
    data object Continued : WizardEvent

    data object WentBack : WizardEvent

    data class OriginChosen(val origin: WizardOrigin) : WizardEvent

    data object BackupRestored : WizardEvent

    data class HomeChecked(val isHomeApp: Boolean) : WizardEvent

    data object HomeDeclined : WizardEvent

    data object HomePutOff : WizardEvent

    data class AccessChecked(val granted: Set<AccessKind>) : WizardEvent

    data class AccessWanted(val kind: AccessKind) : WizardEvent

    data class AccessRefused(val kind: AccessKind, val asksInSettings: Boolean) : WizardEvent

    data class AccessPutOff(val kind: AccessKind) : WizardEvent
}
