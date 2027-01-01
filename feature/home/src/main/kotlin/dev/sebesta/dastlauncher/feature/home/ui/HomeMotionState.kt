package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import dev.sebesta.dastlauncher.core.designsystem.motion.motionDurationScale
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Stable
internal class HomeMotionState(
    private val scope: CoroutineScope,
    private val searchTransition: HomeSearchTransition,
) {
    val overscrollPx = mutableFloatStateOf(0f)

    var density: Density = Density(1f)
    var reducedMotion: Boolean = false
    var searchDragEnabled: Boolean = false
    var onOpenSearchRequested: () -> Unit = {}

    private var mode: DragMode = DragMode.None
    private var overscrollJob: Job? = null

    fun onVerticalDrag(travelPx: Float, downward: Boolean) {
        if (!travelPx.isFinite()) return
        if (downward) {
            mode = DragMode.Down
            overscrollJob?.cancel()
            val maxTravel = with(density) { HomeMotionDefaults.OverscrollMaxTravel.toPx() }
            val resistance = with(density) { HomeMotionDefaults.OverscrollResistance.toPx() }
            overscrollPx.floatValue = overscrollOffsetPx(travelPx, maxTravel, resistance)
        } else {
            if (!searchDragEnabled) return
            if (mode != DragMode.Up || !searchTransition.dragging) {
                searchTransition.beginDrag()
            }
            mode = DragMode.Up
            val travel = with(density) { HomeMotionDefaults.SearchDragTravel.toPx() }
            searchTransition.dragTo(searchDragProgress(travelPx, travel))
        }
    }

    fun onVerticalDragEnd(velocityY: Float) {
        when (mode) {
            DragMode.Down -> settleOverscroll(velocityY)

            DragMode.Up -> {
                val commitThreshold = HomeMotionDefaults.SEARCH_COMMIT_THRESHOLD
                val flickVelocity = with(density) { HomeMotionDefaults.SearchFlickVelocity.toPx() }
                val velocityUp = if (velocityY.isFinite()) -velocityY else 0f
                val thrownBack = velocityUp <= -with(density) { HomeTokens.SwipeFlingVelocity.toPx() }
                val commit = searchTransition.dragging && !thrownBack && shouldCommitSearch(
                    progress = searchTransition.progress.floatValue,
                    velocityUpPxPerSecond = velocityUp,
                    commitThreshold = commitThreshold,
                    flickVelocityPxPerSecond = flickVelocity,
                    flickMinProgress = HomeMotionDefaults.SEARCH_FLICK_MIN_PROGRESS,
                )
                val travel = with(density) { HomeMotionDefaults.SearchDragTravel.toPx() }
                searchTransition.release(
                    commit = commit,
                    reducedMotion = reducedMotion,
                    velocity = searchReleaseVelocity(commit, velocityUp, flickVelocity) / travel,
                )
                if (commit) onOpenSearchRequested()
            }

            DragMode.None -> Unit
        }
        mode = DragMode.None
    }

    fun onVerticalDragCancel() {
        when (mode) {
            DragMode.Down -> settleOverscroll(velocityY = 0f)
            DragMode.Up -> searchTransition.release(commit = false, reducedMotion = reducedMotion)
            DragMode.None -> Unit
        }
        mode = DragMode.None
    }

    fun reset() {
        overscrollJob?.cancel()
        if (mode == DragMode.Up && searchTransition.dragging) {
            searchTransition.release(commit = false, reducedMotion = reducedMotion)
        }
        mode = DragMode.None
        overscrollPx.floatValue = 0f
    }

    private fun settleOverscroll(velocityY: Float) {
        val current = overscrollPx.floatValue
        if (current == 0f) return
        overscrollJob?.cancel()
        overscrollJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (reducedMotion || coroutineContext.motionDurationScale() <= 0f) {
                overscrollPx.floatValue = 0f
            } else {
                val maxTravel = with(density) { HomeMotionDefaults.OverscrollMaxTravel.toPx() }
                val resistance = with(density) { HomeMotionDefaults.OverscrollResistance.toPx() }
                val velocity = overscrollReleaseVelocity(velocityY, current, maxTravel, resistance)
                animate(current, 0f, velocity, HomeMotionDefaults.overscrollSpringSpec()) { value, _ ->
                    overscrollPx.floatValue = value
                }
                overscrollPx.floatValue = 0f
            }
        }
    }

    private enum class DragMode {
        None,
        Down,
        Up,
    }
}
