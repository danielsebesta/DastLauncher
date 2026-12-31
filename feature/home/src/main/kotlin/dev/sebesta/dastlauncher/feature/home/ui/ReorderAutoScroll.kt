package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.unit.Density
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class ReorderAutoScroll(
    private val listState: ScrollableState,
    private val onScrolled: (Float) -> Unit,
) {
    private var scope: CoroutineScope? = null
    private var zones = ReorderScrollZones()
    private var job: Job? = null

    fun configure(scope: CoroutineScope, metrics: HomeMetrics, density: Density) {
        this.scope = scope
        zones = with(density) {
            ReorderScrollZones(
                top = metrics.columnStart + HomeTokens.ReorderScrollZone.toPx(),
                bottom = metrics.windowHeight - metrics.bottomInset - HomeTokens.ReorderScrollZone.toPx(),
                step = HomeTokens.ReorderScrollStep.toPx(),
            )
        }
    }

    fun follow(rowCentre: () -> Float?) {
        if (job?.isActive == true) return
        job = scope?.launch {
            do {
                withFrameNanos { }
                val scrolled = listState.scrollBy(zones.speedAt(rowCentre()))
                if (scrolled != 0f) onScrolled(scrolled)
            } while (scrolled != 0f)
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}

internal data class ReorderScrollZones(
    private val top: Float = Float.NEGATIVE_INFINITY,
    private val bottom: Float = Float.POSITIVE_INFINITY,
    private val step: Float = 0f,
) {
    fun speedAt(centre: Float?): Float = when {
        centre == null -> 0f
        centre < top -> -step
        centre > bottom -> step
        else -> 0f
    }
}
