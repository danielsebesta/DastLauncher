package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

internal interface LaunchMarkStore {
    val marks: StateFlow<LaunchMarks>

    fun recordLaunch(id: AppEntryId, firstInstallTime: Long)
}
