package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeDastButtonDevice(
    var missing: Set<DastButtonAction> = emptySet(),
    var busy: Boolean = false,
) : DastButtonDevice {
    val torchState = MutableStateFlow(TorchState(available = true, on = false))
    var capabilityReads = 0
        private set

    override val torch: StateFlow<TorchState> = torchState

    override fun setTorch(on: Boolean): Boolean {
        if (busy) return false
        torchState.value = TorchState(available = true, on = on)
        return true
    }

    override fun capabilities(): DastButtonCapabilities {
        capabilityReads++
        return DastButtonCapabilities(missing)
    }
}
