package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Duration

internal class FakeModesOverrideStore(modeId: String? = null, endsAt: Long? = null) : ModesOverrideStore {
    override val manualModeId = MutableStateFlow(modeId)
    override val timerEndsAt = MutableStateFlow(endsAt)

    override suspend fun setManualModeId(modeId: String?) {
        timerEndsAt.value = null
        manualModeId.value = modeId
    }

    override suspend fun startTimer(modeId: String, duration: Duration) = setManualModeId(modeId)
}
