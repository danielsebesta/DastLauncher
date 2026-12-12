package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.StateFlow

/** Never given a private entry: nothing about private apps may be stored. */
internal interface LaunchMarkStore {
    val marks: StateFlow<LaunchMarks>

    fun recordLaunch(id: AppEntryId, firstInstallTime: Long)
}
