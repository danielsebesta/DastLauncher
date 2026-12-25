package dev.sebesta.dastlauncher.feature.settings.backup

internal interface BackupUndoCopyStore {
    suspend fun save(bytes: ByteArray)

    suspend fun read(): ByteArray?

    suspend fun clear()
}
