package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.InstallState
import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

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
