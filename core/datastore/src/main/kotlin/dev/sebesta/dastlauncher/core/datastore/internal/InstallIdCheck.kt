package dev.sebesta.dastlauncher.core.datastore.internal

import dev.sebesta.dastlauncher.core.datastore.InstallState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/**
 * The four cases of settings rule 67 and the discard of rule 68, over two copies of the install ID and the data
 * DastLauncher stored.
 *
 * The check runs before anything reads storage, so no reader sees a half-reset state. Every registered store is reset
 * first and the new ID is written last: when a reset fails no ID is written, and the next start tries again.
 *
 * It runs while `Application.onCreate` waits for it, so the files it touches are read and written on [io]: the main
 * thread does no disk work of its own, and the reference file is read while the settings store loads.
 */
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
        // A fresh install has no data of its own, so what a registered store holds did not come from this install.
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
        // This deletes the reference copy with the rest of the no-backup directory. A reset that fails below leaves no
        // ID behind, so the next start finds both copies missing or mismatched and resets the stores again.
        withContext(io) { storedData.delete() }
        registry.resetAll()
        val installId = newInstallId()
        withContext(io) { reference.write(installId) }
        settings.writeInstallId(installId)
        return InstallState.TransferredDataDiscarded
    }
}
