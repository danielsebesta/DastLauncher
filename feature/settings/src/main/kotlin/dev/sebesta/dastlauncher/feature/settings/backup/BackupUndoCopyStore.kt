package dev.sebesta.dastlauncher.feature.settings.backup

internal interface BackupUndoCopyStore {
    suspend fun save(bytes: ByteArray)
}
