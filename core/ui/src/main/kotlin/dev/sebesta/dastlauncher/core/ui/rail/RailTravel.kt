package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

internal class RailTravel {
    private val unfold = RailUnfold()

    var shift by mutableFloatStateOf(0f)
        private set

    fun open(layout: RailLayout): RailGeometry = unfold.geometry(layout)

    fun openAround(y: Float) = unfold.start(y)

    fun begin(y: Float, layout: RailLayout) {
        shift = 0f
        follow(y, layout)
    }

    fun follow(y: Float, layout: RailLayout) {
        shift = if (layout.room == null) 0f else RailShift.following(y, shift, open(layout))
    }
}
