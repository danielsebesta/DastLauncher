package dev.sebesta.dastlauncher.core.datastore.internal

import dev.sebesta.dastlauncher.core.datastore.InstallState

/**
 * The four cases of settings rule 67 and the discard of rule 68, over two copies of the install ID and the data
 * DastLauncher stored.
 */
internal class InstallIdCheck(
    private val reference: InstallIdFile,
    private val settings: SettingsInstallId,
    private val storedData: StoredData,
) {
    suspend fun run(): InstallState {
        val referenceId = reference.read()
        val settingsId = settings.installId()
        return when {
            referenceId == null && settingsId == null -> createBoth()
            referenceId == null -> discard()
            settingsId == null -> restoreSettingsCopy(referenceId)
            referenceId == settingsId -> InstallState.Unchanged
            else -> discard()
        }
    }

    private suspend fun createBoth(): InstallState {
        val installId = newInstallId()
        reference.write(installId)
        settings.writeInstallId(installId)
        return InstallState.FreshInstall
    }

    private suspend fun restoreSettingsCopy(referenceId: String): InstallState {
        settings.writeInstallId(referenceId)
        return InstallState.SettingsCopyRestored
    }

    private suspend fun discard(): InstallState {
        storedData.delete()
        val installId = newInstallId()
        reference.write(installId)
        settings.replaceWith(installId)
        return InstallState.TransferredDataDiscarded
    }
}
