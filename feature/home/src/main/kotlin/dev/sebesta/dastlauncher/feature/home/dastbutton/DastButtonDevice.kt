package dev.sebesta.dastlauncher.feature.home.dastbutton

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The device side of the Dast Button: the torch, and which actions this device can run. */
internal interface DastButtonDevice {
    /** The torch, followed live while collected. */
    val torch: Flow<TorchState>

    /** Switches the torch; false when the system refused, such as while another app holds the camera. */
    fun setTorch(on: Boolean): Boolean

    fun capabilities(): DastButtonCapabilities
}

/** A device with no torch that can run everything else; previews and tests that do not care use it. */
internal object IdleDastButtonDevice : DastButtonDevice {
    override val torch: Flow<TorchState> = flowOf(TorchState())

    override fun setTorch(on: Boolean): Boolean = false

    override fun capabilities(): DastButtonCapabilities = DastButtonCapabilities()
}
