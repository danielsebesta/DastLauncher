package dev.sebesta.dastlauncher.home

import app.cash.turbine.test
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val homeRole = FakeHomeRoleRepository(isHomeAppOnDevice = false)
    private val viewModel = HomeViewModel(homeRole)

    @Test
    fun asksForTheHomeRoleWhileAnotherAppIsHome() = runTest {
        viewModel.loadedUiState().test {
            assertEquals(HomeUiState.HomeRoleMissing, awaitItem())
        }
    }

    @Test
    fun showsTheHomeOnceTheRoleIsGrantedAndRefreshed() = runTest {
        viewModel.loadedUiState().test {
            assertEquals(HomeUiState.HomeRoleMissing, awaitItem())

            homeRole.isHomeAppOnDevice = true
            viewModel.refreshHomeRole()

            assertEquals(HomeUiState.HomeRoleHeld, awaitItem())
        }
    }

    @Test
    fun asksAgainWhenAnotherAppTakesTheRole() = runTest {
        homeRole.isHomeAppOnDevice = true
        homeRole.refresh()

        viewModel.loadedUiState().test {
            assertEquals(HomeUiState.HomeRoleHeld, awaitItem())

            homeRole.isHomeAppOnDevice = false
            viewModel.refreshHomeRole()

            assertEquals(HomeUiState.HomeRoleMissing, awaitItem())
        }
    }

    // Whether the initial Loading value reaches the collector depends on dispatch timing, so the tests skip it.
    private fun HomeViewModel.loadedUiState() = uiState.filterNot { it == HomeUiState.Loading }
}
