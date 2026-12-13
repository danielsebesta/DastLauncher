package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.InstallState
import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The install origin the install-ID guard of settings rules 66-68 reports: the same two copies of the one install
 * ID, never a second one. [InstallOriginSource] only reads the answer out; it creates no ID of its own.
 *
 * The guard already ran when the process started, so in the normal flow this check finds both copies equal and
 * answers [InstallOrigin.LOCAL] without touching a store. It re-checks rather than caching the startup answer,
 * because the copies could disagree again if a file was removed while running; then the guard discards the stored
 * data exactly as at startup (rule 68) and this answers [InstallOrigin.TRANSFERRED], which the page refuses. A
 * settings copy restored from the reference copy is this install's data, so it answers [InstallOrigin.LOCAL] too.
 */
internal class GuardInstallOriginSource @Inject constructor(
    private val guard: InstallIdGuard,
) : InstallOriginSource {
    override suspend fun origin(): InstallOrigin = withContext(Dispatchers.IO) {
        when (guard.check()) {
            InstallState.FreshInstall -> InstallOrigin.FRESH
            InstallState.Unchanged, InstallState.SettingsCopyRestored -> InstallOrigin.LOCAL
            InstallState.TransferredDataDiscarded -> InstallOrigin.TRANSFERRED
        }
    }
}
