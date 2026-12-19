package dev.sebesta.dastlauncher.core.datastore.internal

import dev.sebesta.dastlauncher.core.datastore.InstallState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

internal class InstallIdCheck(
    private val reference: InstallIdFile,
    private val settings: SettingsInstallId,
    private val storedData: StoredData,
    private val registry: InstallResetRegistry,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun run(): InstallState {
        val (referenceId, settingsId) = coroutineScope {
            val referenceRead = async(io) { reference.read() }
            val settingsId = settings.installId()
            referenceRead.await() to settingsId
        }
        return when {
            referenceId == null && settingsId == null -> createBoth()
            referenceId == null -> discard()
            settingsId == null -> restoreSettingsCopy(referenceId)
            referenceId == settingsId -> InstallState.Unchanged
            else -> discard()
        }
    }

    private suspend fun createBoth(): InstallState {
        registry.resetAll()
        val installId = newInstallId()
        withContext(io) { reference.write(installId) }
        settings.writeInstallId(installId)
        return InstallState.FreshInstall
    }

    private suspend fun restoreSettingsCopy(referenceId: String): InstallState {
        settings.writeInstallId(referenceId)
        return InstallState.SettingsCopyRestored
    }

    private suspend fun discard(): InstallState {
        withContext(io) { storedData.delete() }
        registry.resetAll()
        val installId = newInstallId()
        withContext(io) { reference.write(installId) }
        settings.writeInstallId(installId)
        return InstallState.TransferredDataDiscarded
    }
}
