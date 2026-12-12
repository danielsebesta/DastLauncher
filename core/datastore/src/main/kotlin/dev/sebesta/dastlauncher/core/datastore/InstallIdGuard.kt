package dev.sebesta.dastlauncher.core.datastore

/**
 * Compares the two copies of the install ID and discards stored data that came from another install
 * (settings rules 66–68).
 */
interface InstallIdGuard {
    /**
     * Runs the check and reports what it found. It is meant to run once per process, before anything opens the
     * database or the settings store for normal use.
     */
    fun check(): InstallState
}
