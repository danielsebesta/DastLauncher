package dev.sebesta.dastlauncher.data.apps

import kotlinx.coroutines.CancellationException

/**
 * Runs a read of the system. Anything the system throws (a revoked permission, a dead service, a profile that just
 * went) means "could not read" and gives null; cancellation passes through.
 */
internal inline fun <T : Any> attempt(block: () -> T): T? =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (ignored: Exception) {
        null
    }
