package dev.sebesta.dastlauncher.core.datastore.internal

internal interface SettingsInstallId {
    suspend fun installId(): String?

    suspend fun writeInstallId(installId: String)
}
