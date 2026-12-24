package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import dev.sebesta.dastlauncher.core.designsystem.motion.expressiveSpatialSpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Stable
internal class UpwardLift(private val scope: CoroutineScope) {
    var spec: FiniteAnimationSpec<Float> = spring()

    private val px = Animatable(0f)

    val value: Int get() = px.value.roundToInt()

    fun hold(): Float = px.value.also(::holdAt)

    fun holdAt(grownPx: Float) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) { px.snapTo(grownPx) }
    }

    fun settleFrom(grownPx: Float) {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            px.snapTo(grownPx)
            px.animateTo(0f, spec)
        }
    }
}

@Composable
internal fun rememberUpwardLift(): UpwardLift {
    val scope = rememberCoroutineScope()
    val lift = remember(scope) { UpwardLift(scope) }
    lift.spec = expressiveSpatialSpec()
    return lift
}

internal fun Modifier.growsUpwardsBy(lift: UpwardLift): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val above = lift.value
    layout(placeable.width, (placeable.height - above).coerceAtLeast(0)) { placeable.place(0, -above) }
}
