package dev.sebesta.dastlauncher.setup

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.home.FakeHomeRoleRepository
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SetupViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = false)
    private val viewModel = SetupViewModel(homeRole)

    @Test
    fun followsTheHomeRoleEachTimeItIsRefreshed() = runTest {
        // Whether the initial Loading value reaches the collector depends on dispatch timing, so it is skipped.
        viewModel.uiState.filterNot { it == SetupUiState.Loading }.test {
            assertEquals(SetupUiState.HomeRoleMissing, awaitItem())

            homeRole.isHomeAppOnDevice = true
            viewModel.refreshHomeRole()
            assertEquals(SetupUiState.HomeRoleHeld, awaitItem())

            homeRole.isHomeAppOnDevice = false
            viewModel.refreshHomeRole()
            assertEquals(SetupUiState.HomeRoleMissing, awaitItem())
        }
    }
}
