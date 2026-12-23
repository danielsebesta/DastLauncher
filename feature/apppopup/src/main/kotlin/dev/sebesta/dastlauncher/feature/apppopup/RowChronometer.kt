package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class RowChronometer(
    val baseMillis: Long,
    val countsDown: Boolean = false,
) {
    override fun toString(): String = "RowChronometer(countsDown=$countsDown)"
}
