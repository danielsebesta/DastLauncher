package dev.sebesta.dastlauncher.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface DoNotDisturbSource {
    val doNotDisturbOn: Flow<Boolean>

    object AlwaysOff : DoNotDisturbSource {
        override val doNotDisturbOn: Flow<Boolean> = flowOf(false)
    }
}
