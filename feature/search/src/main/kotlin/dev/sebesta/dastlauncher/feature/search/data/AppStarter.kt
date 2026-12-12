package dev.sebesta.dastlauncher.feature.search.data

import dev.sebesta.dastlauncher.core.model.AppEntryId

internal interface AppStarter {
    /** Starts the app's activity in its own profile. False when it can no longer be started. */
    fun start(id: AppEntryId): Boolean
}
