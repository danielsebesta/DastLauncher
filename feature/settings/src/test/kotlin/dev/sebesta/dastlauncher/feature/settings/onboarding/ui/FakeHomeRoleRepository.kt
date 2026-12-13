package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.data.homerole.HomeRoleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Behaves like the real repository: a change on the device shows only after [refresh]. */
class FakeHomeRoleRepository(var isHomeAppOnDevice: Boolean) : HomeRoleRepository {
    private val lastReadIsHomeApp = MutableStateFlow(isHomeAppOnDevice)

    override val isHomeApp: StateFlow<Boolean> = lastReadIsHomeApp

    override fun refresh() {
        lastReadIsHomeApp.value = isHomeAppOnDevice
    }
}
