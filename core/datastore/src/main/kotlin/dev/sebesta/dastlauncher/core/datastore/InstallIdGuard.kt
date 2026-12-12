package dev.sebesta.dastlauncher.core.datastore

/**
 * Compares the two copies of the install ID and discards stored data that came from another install
 * (settings rules 66–68). The data is discarded by resetting every registered [ResettableStore].
 */
interface InstallIdGuard {
    /**
     * Runs the check and reports what it found. It blocks until every store is reset, and it is meant to run once per
     * process, in `Application.onCreate` right after the graph is built and before anything opens a store: the graph
     * holds stores but opens none until a reader asks, and no activity, service or receiver exists yet.
     */
    fun check(): InstallState
}
