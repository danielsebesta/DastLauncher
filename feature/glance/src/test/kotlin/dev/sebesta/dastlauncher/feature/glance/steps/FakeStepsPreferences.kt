package dev.sebesta.dastlauncher.feature.glance.steps

import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeStepsPreferences(on: Boolean = false) : StepsPreferences {
    override val enabled = MutableStateFlow(on)

    override suspend fun setEnabled(on: Boolean) {
        enabled.value = on
    }
}
