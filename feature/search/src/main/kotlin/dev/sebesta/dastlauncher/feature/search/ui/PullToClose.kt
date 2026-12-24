package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity

internal class PullToClose(
    private val distance: Float,
    private val flingDistance: Float,
    private val flingVelocity: Float,
    private val onClose: () -> Unit,
) : NestedScrollConnection {
    private var pulled = 0f

    fun pull(delta: Float) {
        pulled = (pulled + delta).coerceAtLeast(0f)
    }

    fun release(velocity: Float) {
        val closes = pulled >= distance || (pulled >= flingDistance && velocity >= flingVelocity)
        pulled = 0f
        if (closes) onClose()
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source == NestedScrollSource.UserInput) {
            if (consumed.y != 0f) pulled = 0f
            pull(available.y)
        }
        return Offset.Zero
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        release(available.y)
        return Velocity.Zero
    }
}
