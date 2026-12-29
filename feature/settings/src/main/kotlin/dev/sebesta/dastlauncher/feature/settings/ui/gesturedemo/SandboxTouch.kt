package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureFeedback
import dev.sebesta.dastlauncher.core.gestures.GestureOutcome
import dev.sebesta.dastlauncher.core.gestures.GestureTouchContext
import dev.sebesta.dastlauncher.core.gestures.HomeGestureRecognizer
import dev.sebesta.dastlauncher.core.gestures.TouchOrigin
import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule

internal class SandboxTouch(
    private val density: Density,
    private val slopPx: Float,
    private val recognizer: HomeGestureRecognizer,
    private val context: GestureTouchContext,
    private val onTravel: (Float) -> Unit,
    private val onGesture: (ConfigurableGesture) -> Unit,
) {
    private val velocity = VelocityTracker()
    private var start = Offset.Zero
    private var claimed: Boolean? = null

    val canHold: Boolean get() = context.origin == TouchOrigin.EmptySpace

    fun down(change: PointerInputChange) {
        start = change.position
        claimed = if (canHold) true else null
        velocity.resetTracking()
        velocity.addPosition(change.uptimeMillis, change.position)
        recognizer.onDown(dp(start.x), dp(start.y), change.uptimeMillis, context)
        change.consume()
    }

    fun held(uptimeMillis: Long) = report(recognizer.onTick(uptimeMillis))

    fun moved(change: PointerInputChange) {
        velocity.addPosition(change.uptimeMillis, change.position)
        val moved = change.position - start
        if (claimed == null && moved.getDistance() > slopPx) claimed = RowSwipeRule.isSideways(moved.x, moved.y)
        if (claimed == true) {
            onTravel(if (canHold) moved.y else moved.x)
            change.consume()
        }
        report(recognizer.onMove(dp(change.position.x), dp(change.position.y), change.uptimeMillis))
    }

    fun lifted(change: PointerInputChange) {
        velocity.addPosition(change.uptimeMillis, change.position)
        val speed = velocity.calculateVelocity()
        onTravel(0f)
        change.consume()
        val outcome = recognizer.onUp(
            dp(change.position.x),
            dp(change.position.y),
            change.uptimeMillis,
            dp(speed.x),
            dp(speed.y),
        )
        if (outcome is GestureOutcome.Recognized) onGesture(outcome.gesture)
    }

    fun cancelled() {
        onTravel(0f)
        recognizer.onCancel()
    }

    private fun report(feedback: GestureFeedback) {
        if (feedback == GestureFeedback.LongPressRecognized) onGesture(ConfigurableGesture.LongPress)
    }

    private fun dp(px: Float): Float = px / density.density
}
