package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.withoutEventHandling
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class HomePull {
    var effect: OverscrollEffect? = null
    var scope: CoroutineScope? = null
    private var followed = 0f

    fun follow(distance: Float) {
        val pull = effect ?: return
        val delta = distance - followed
        followed = distance
        pull.applyToScroll(Offset(0f, delta), NestedScrollSource.UserInput) { Offset.Zero }
    }

    fun release() {
        followed = 0f
        val pull = effect ?: return
        if (!pull.isInProgress) return
        scope?.launch { pull.applyToFling(Velocity.Zero) { it } }
    }
}

internal fun Modifier.pulledBy(pull: OverscrollEffect?): Modifier =
    if (pull == null) this else overscroll(pull.withoutEventHandling())
