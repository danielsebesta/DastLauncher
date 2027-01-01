package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
internal class RowLanding {
    var row by mutableStateOf<Row?>(null)
        private set

    var lift by mutableFloatStateOf(0f)
        private set

    fun begin(key: String, distance: Float) {
        row = Row(key, distance)
        lift = 1f
    }

    fun end() {
        row = null
    }

    fun offsetOf(key: String): Float = row?.takeIf { it.key == key }?.let { it.distance * lift } ?: 0f

    suspend fun settle(spec: AnimationSpec<Float>) {
        val settled = row ?: return
        animate(1f, 0f, animationSpec = spec) { value, _ -> if (row === settled) lift = value }
        if (row === settled) end()
    }

    class Row(val key: String, val distance: Float)
}
