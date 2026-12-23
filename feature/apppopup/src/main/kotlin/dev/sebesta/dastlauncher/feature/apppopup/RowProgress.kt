package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowProgress(
    val fraction: Float? = null,
    val segments: List<Float> = emptyList(),
    val points: List<Float> = emptyList(),
) {
    override fun toString(): String =
        "RowProgress(determinate=${fraction != null}, segments=${segments.size}, points=${points.size})"
}
