package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import dev.sebesta.dastlauncher.core.designsystem.motion.expressiveSpatialSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
internal class WidgetResizeState(private val scope: CoroutineScope) {
    var spec: FiniteAnimationSpec<Float> = spring()

    var holdsHeight by mutableStateOf(false)
        private set
    var grip by mutableStateOf<ResizeGrip?>(null)
        private set
    var heightPx by mutableFloatStateOf(0f)
        private set
    var liftPx by mutableFloatStateOf(0f)
        private set
    var touches by mutableIntStateOf(0)
        private set
    var chosenDp by mutableIntStateOf(0)
        private set

    private var naturalPx = 0
    private var grabbedHeight = 0f
    private var grabbedLift = 0f
    private var settling: Job? = null

    fun begin() {
        touches = 0
        grip = null
    }

    fun hold(heightDp: Int) {
        chosenDp = heightDp
        if (!holdsHeight) heightPx = naturalPx.toFloat()
        holdsHeight = true
    }

    fun letGo() {
        settling?.cancel()
        liftPx = 0f
        holdsHeight = false
    }

    fun grab(grip: ResizeGrip) {
        settling?.cancel()
        this.grip = grip
        grabbedHeight = heightPx
        grabbedLift = liftPx
    }

    fun drag(travelPx: Float, limitsPx: ClosedFloatingPointRange<Float>) {
        val held = grip ?: return
        val lowest = minOf(limitsPx.start, grabbedHeight)
        val highest = maxOf(limitsPx.endInclusive, grabbedHeight)
        heightPx = (grabbedHeight + held.sign * travelPx).coerceIn(lowest, highest)
        if (held == ResizeGrip.Top) liftPx = grabbedLift + heightPx - grabbedHeight
    }

    fun settleAt(heightDp: Int, targetPx: Float) {
        chosenDp = heightDp
        grip = null
        touches++
        settling?.cancel()
        settling = scope.launch {
            launch { animate(heightPx, targetPx, animationSpec = spec) { value, _ -> heightPx = value } }
            animate(liftPx, 0f, animationSpec = spec) { value, _ -> liftPx = value }
        }
    }

    fun Modifier.heldHeight(): Modifier = layout { measurable, constraints ->
        val held = if (holdsHeight) heightPx.roundToInt().coerceAtLeast(1) else null
        val placeable = measurable.measure(
            if (held == null) constraints else constraints.copy(minHeight = held, maxHeight = held),
        )
        if (held == null) naturalPx = placeable.height
        val lift = if (held == null) 0 else liftPx.roundToInt()
        layout(placeable.width, (placeable.height - lift).coerceAtLeast(0)) { placeable.place(0, -lift) }
    }
}

@Composable
internal fun rememberWidgetResizeState(): WidgetResizeState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) { WidgetResizeState(scope) }
    state.spec = expressiveSpatialSpec()
    return state
}
