package dev.sebesta.dastlauncher.feature.glance.steps

import androidx.compose.runtime.Immutable

@Immutable
data class StepsState(
    val available: Boolean = false,
    val on: Boolean = false,
    val count: Long? = null,
) {
    override fun toString(): String = "StepsState(available=$available, on=$on)"
}
