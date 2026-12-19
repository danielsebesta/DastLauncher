package dev.sebesta.dastlauncher.data.shortcuts

import kotlinx.coroutines.flow.StateFlow

interface PinRequestSession {
    val sheet: StateFlow<PinSheet?>

    suspend fun receive(request: IncomingPinRequest): Boolean

    suspend fun receiveAndConfirm(request: IncomingPinRequest): PinOutcome?

    suspend fun confirm(): PinOutcome

    fun cancel()

    fun close()
}
