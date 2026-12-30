package dev.sebesta.dastlauncher.feature.glance.clockstyle

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState

@Composable
fun GlanceClockStylePicker(
    visible: Boolean,
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    ClockStylePicker(visible, state.clockStyle, state.clock, state.dotMatrix, onEvent, onDismiss)
}

@Composable
internal fun ClockStylePicker(
    visible: Boolean,
    selected: GlanceClockStyle,
    clock: String,
    dotMatrix: DotMatrixClockOptions,
    onEvent: (GlanceEvent) -> Unit,
    onDismiss: () -> Unit,
) {
    RetainedSheet(visible = visible) {
        ClockStyleSheet(
            selected = selected,
            clock = clock,
            onSelect = {
                onEvent(GlanceEvent.ClockStyleChanged(it))
                if (it != GlanceClockStyle.DotMatrix) onDismiss()
            },
            onDismiss = onDismiss,
            dotMatrix = dotMatrix,
            onDotMatrixChange = { onEvent(GlanceEvent.DotMatrixOptionsChanged(it)) },
        )
    }
}
