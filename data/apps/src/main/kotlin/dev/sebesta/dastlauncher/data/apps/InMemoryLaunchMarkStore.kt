package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class InMemoryLaunchMarkStore @Inject constructor(clock: WallClock) : LaunchMarkStore {
    private val state = MutableStateFlow(LaunchMarks(firstRunAt = clock.now()))

    override val marks: StateFlow<LaunchMarks> = state.asStateFlow()

    override fun recordLaunch(id: AppEntryId, firstInstallTime: Long) {
        state.update { it.copy(launchedInstallTimes = it.launchedInstallTimes + (id to firstInstallTime)) }
    }
}
