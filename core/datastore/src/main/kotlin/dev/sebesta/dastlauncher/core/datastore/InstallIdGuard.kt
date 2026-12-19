package dev.sebesta.dastlauncher.core.datastore

interface InstallIdGuard {
    fun check(): InstallState
}
