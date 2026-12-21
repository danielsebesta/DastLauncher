package dev.sebesta.dastlauncher.core.ui.firstframe

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember

@Composable
fun FirstFrameReadyWhen(ready: Boolean) {
    val gate = (LocalActivity.current as? FirstFrameGateOwner)?.firstFrameGate ?: return
    val holder = remember(gate) { gate.holder() }
    SideEffect { if (ready) holder.ready = true }
}
