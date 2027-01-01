package dev.sebesta.dastlauncher.core.common

import kotlinx.coroutines.flow.Flow

interface DoNotDisturbSource {
    val doNotDisturbOn: Flow<Boolean>
}
