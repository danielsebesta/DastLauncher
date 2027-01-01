package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import java.time.Duration

internal class FakeModesOverrideStore : ModesOverrideStore {
    override val manualModeId = MutableStateFlow<String?>(null)

    override val timerEndsAt: Flow<Long?> = flowOf(null)

    override suspend fun setManualModeId(modeId: String?) {
        manualModeId.value = modeId
    }

    override suspend fun startTimer(modeId: String, duration: Duration) = setManualModeId(modeId)
}
