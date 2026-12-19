package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
internal class RowSwipeState(private val scope: CoroutineScope) {
    private var key by mutableStateOf<String?>(null)
    private val offset = Animatable(0f)

    fun offsetOf(id: String): Float = if (key == id) offset.value else 0f

    fun isSwiped(id: String): Boolean = key == id

    fun pull(id: String, signedOffset: Float) {
        key = id
        scope.launch { offset.snapTo(signedOffset) }
    }

    fun release(animated: Boolean, spec: AnimationSpec<Float>) {
        scope.launch {
            if (animated) offset.animateTo(0f, spec) else offset.snapTo(0f)
            key = null
        }
    }
}
