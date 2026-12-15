package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** A torch in memory that refuses while [busy], and a device that cannot run [missing]. */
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
