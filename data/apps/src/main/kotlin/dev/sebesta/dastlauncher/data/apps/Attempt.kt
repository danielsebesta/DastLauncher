package dev.sebesta.dastlauncher.data.apps

import kotlinx.coroutines.CancellationException

internal inline fun <T : Any> attempt(block: () -> T): T? =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (ignored: Exception) {
        null
    }
