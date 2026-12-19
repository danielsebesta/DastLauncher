package dev.sebesta.dastlauncher.feature.home.dastbutton

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

internal interface DastButtonDevice {
    val torch: Flow<TorchState>

    fun setTorch(on: Boolean): Boolean

    fun capabilities(): DastButtonCapabilities
}

internal object IdleDastButtonDevice : DastButtonDevice {
    override val torch: Flow<TorchState> = flowOf(TorchState())

    override fun setTorch(on: Boolean): Boolean = false

    override fun capabilities(): DastButtonCapabilities = DastButtonCapabilities()
}
