package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

internal class SpringOverscrollEffect(
    private val scope: CoroutineScope,
    private val limitPx: Float,
    private val settleSpec: AnimationSpec<Float>,
) : OverscrollEffect {
    private var pull by mutableStateOf(Offset.Zero)
    private var settling: Job? = null

    val translation: Offset get() = Offset(rubberBand(pull.x, limitPx), rubberBand(pull.y, limitPx))

    override val isInProgress: Boolean get() = pull != Offset.Zero

    override val node: DelegatableNode = TranslationNode { translation }

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        settling?.cancel()
        val released = Offset(releasedBy(pull.x, delta.x), releasedBy(pull.y, delta.y))
        pull += released
        val toScroll = delta - released
        val scrolled = performScroll(toScroll)
        val leftover = toScroll - scrolled
        if (source != NestedScrollSource.UserInput) return released + scrolled
        pull += leftover
        return delta
    }

    override suspend fun applyToFling(velocity: Velocity, performFling: suspend (Velocity) -> Velocity) {
        val left = if (pull == Offset.Zero) performFling(velocity) else velocity
        settle(left)
    }

    private fun settle(velocity: Velocity) {
        settling?.cancel()
        if (pull == Offset.Zero && velocity == Velocity.Zero) return
        val start = pull
        settling = scope.launch {
            launch { settleAxis(start.x, velocity.x) { pull = pull.copy(x = it) } }
            launch { settleAxis(start.y, velocity.y) { pull = pull.copy(y = it) } }
        }
    }

    private suspend fun settleAxis(from: Float, velocity: Float, onValue: (Float) -> Unit) {
        if (from == 0f && velocity == 0f) return
        animate(from, 0f, velocity.coerceIn(-MAX_KICK * limitPx, MAX_KICK * limitPx), settleSpec) { value, _ ->
            onValue(value)
        }
    }

    private fun releasedBy(pulled: Float, delta: Float): Float = when {
        pulled == 0f || delta == 0f || sign(delta) == sign(pulled) -> 0f
        abs(delta) >= abs(pulled) -> -pulled
        else -> delta
    }

    private class TranslationNode(private val translation: () -> Offset) : Modifier.Node(), LayoutModifierNode {
        override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
            val placeable = measurable.measure(constraints)
            return layout(placeable.width, placeable.height) {
                placeable.placeWithLayer(0, 0) {
                    val offset = translation()
                    translationX = offset.x
                    translationY = offset.y
                }
            }
        }
    }

    private companion object {
        const val MAX_KICK = 8f
    }
}
