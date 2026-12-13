package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import dev.sebesta.dastlauncher.feature.settings.backup.InstallOriginSource

/** The answer the install-ID check would give: this install's data, or another install's (issue #54). */
internal class FakeInstallOrigin(var current: InstallOrigin = InstallOrigin.LOCAL) : InstallOriginSource {
    var asks: Int = 0
        private set

    override suspend fun origin(): InstallOrigin {
        asks += 1
        return current
    }
}
