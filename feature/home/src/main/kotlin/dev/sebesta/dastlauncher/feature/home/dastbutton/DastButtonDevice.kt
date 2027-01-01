package dev.sebesta.dastlauncher.feature.home.dastbutton

import kotlinx.coroutines.flow.Flow

internal interface DastButtonDevice {
    val torch: Flow<TorchState>

    fun setTorch(on: Boolean): Boolean

    fun capabilities(): DastButtonCapabilities
}
