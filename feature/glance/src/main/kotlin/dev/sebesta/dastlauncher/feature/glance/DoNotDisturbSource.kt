package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow

/** Whether Do Not Disturb (any restrictive interruption filter) is on, as the system reports changes. */
internal interface DoNotDisturbSource {
    /** Emits the current state first, then every change the system broadcasts. */
    val doNotDisturbOn: Flow<Boolean>
}
