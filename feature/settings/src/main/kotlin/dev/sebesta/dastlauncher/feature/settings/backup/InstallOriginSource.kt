package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.InstallOrigin

internal fun interface InstallOriginSource {
    suspend fun origin(): InstallOrigin
}
