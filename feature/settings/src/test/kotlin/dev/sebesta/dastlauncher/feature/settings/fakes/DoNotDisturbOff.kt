package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import kotlinx.coroutines.flow.flowOf

internal object DoNotDisturbOff : DoNotDisturbSource {
    override val doNotDisturbOn = flowOf(false)
}
