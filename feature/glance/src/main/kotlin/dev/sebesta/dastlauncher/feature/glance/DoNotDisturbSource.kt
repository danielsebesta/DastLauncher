package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

internal interface DoNotDisturbSource {
    val doNotDisturbOn: Flow<Boolean>
}
