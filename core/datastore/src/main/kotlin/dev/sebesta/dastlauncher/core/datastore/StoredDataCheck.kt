package dev.sebesta.dastlauncher.core.datastore

interface StoredDataCheck {
    suspend fun requireReadable()
}
