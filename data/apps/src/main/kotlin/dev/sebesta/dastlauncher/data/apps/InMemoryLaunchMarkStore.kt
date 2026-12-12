package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps launch marks for the life of the process, counting the process start as the first run. After a restart no
 * app is marked new that was installed before it, so the tag can disappear early but never shows wrongly. The
 * customisation table in the database replaces this (see docs/specs/app-index-and-profiles.md, section 7).
 */
@Singleton
internal class InMemoryLaunchMarkStore @Inject constructor(clock: WallClock) : LaunchMarkStore {
    private val state = MutableStateFlow(LaunchMarks(firstRunAt = clock.now()))

    override val marks: StateFlow<LaunchMarks> = state.asStateFlow()

    override fun recordLaunch(id: AppEntryId, firstInstallTime: Long) {
        state.update { it.copy(launchedInstallTimes = it.launchedInstallTimes + (id to firstInstallTime)) }
    }
}
