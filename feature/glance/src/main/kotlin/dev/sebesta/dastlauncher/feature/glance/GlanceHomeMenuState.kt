package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

/** Everything the glance / home menu sheet needs to draw its rows. */
@Immutable
data class GlanceHomeMenuState(
    val nextEvent: Boolean,
    /** True while battery mode is Always (Niagara "Show battery percentage"). */
    val batteryPercentage: Boolean,
    val mediaControlsAvailable: Boolean,
    val mediaControlsHidden: Boolean,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
)
