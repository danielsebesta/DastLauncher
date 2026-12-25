package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged

internal class RowGlide(private var index: Int) {
    private val travel = Animatable(0f)
    private var jumped by mutableFloatStateOf(0f)
    private var height = 0

    val offset: Float
        get() = jumped + travel.value

    fun measured(height: Int) {
        this.height = height
    }

    fun placedAt(next: Int, carried: Boolean) {
        if (index != next && !carried) jumped += (index - next) * height
        index = next
    }

    suspend fun settle(spec: AnimationSpec<Float>) {
        travel.snapTo(travel.value + jumped)
        jumped = 0f
        travel.animateTo(0f, spec)
    }
}

@Composable
internal fun Modifier.glidesToPlace(index: Int, carried: Boolean): Modifier {
    val glide = remember { RowGlide(index) }
    val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    glide.placedAt(index, carried)
    LaunchedEffect(index) { glide.settle(spatial) }
    return onSizeChanged { glide.measured(it.height) }.graphicsLayer { translationY = glide.offset }
}
