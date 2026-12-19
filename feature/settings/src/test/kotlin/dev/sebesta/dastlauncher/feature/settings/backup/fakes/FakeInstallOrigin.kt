package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.data.backup.InstallOrigin
import dev.sebesta.dastlauncher.feature.settings.backup.InstallOriginSource

internal class FakeInstallOrigin(var current: InstallOrigin = InstallOrigin.LOCAL) : InstallOriginSource {
    var asks: Int = 0
        private set

    override suspend fun origin(): InstallOrigin {
        asks += 1
        return current
    }
}
