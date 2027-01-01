package dev.sebesta.dastlauncher.core.datastore

interface ResettableStore {
    val name: String

    suspend fun reset()

    suspend fun requireReadable() = Unit
}
