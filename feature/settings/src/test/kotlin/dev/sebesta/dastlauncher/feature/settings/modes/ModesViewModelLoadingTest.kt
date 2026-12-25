package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ModesViewModelLoadingTest {
    private val dispatcher = StandardTestDispatcher()
    private val home = LauncherMode("home", "Home")
    private val work = LauncherMode("work", "Work")
    private val stored = MutableStateFlow<List<LauncherMode>?>(null)
    private val store = object : ModesStore {
        override val modes: Flow<List<LauncherMode>> = stored.filterNotNull()

        override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next.also { stored.value = it }
    }
    private val override = object : ModesOverrideStore {
        override val manualModeId: Flow<String?> = flowOf(null)

        override suspend fun setManualModeId(modeId: String?) = Unit
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun aDraftSavedBeforeTheStoredModesLoadedKeepsThem() = runTest(dispatcher) {
        ModesViewModel(store, override).saveMode(work)
        runCurrent()

        stored.value = listOf(home)
        runCurrent()

        assertEquals(listOf(home, work), stored.value)
    }

    @Test
    fun theLastModeSavedWithDoNotDisturbTakesItFromTheOthers() = runTest(dispatcher) {
        stored.value = listOf(home.copy(followsDoNotDisturb = true, nfcTagId = "tag-1"))

        ModesViewModel(store, override).saveMode(work.copy(followsDoNotDisturb = true))
        runCurrent()

        assertEquals(
            listOf(home.copy(nfcTagId = "tag-1"), work.copy(followsDoNotDisturb = true)),
            stored.value,
        )
    }

    @Test
    fun aModeDeletedBeforeTheStoredModesLoadedIsTheOnlyOneGone() = runTest(dispatcher) {
        ModesViewModel(store, override).deleteMode(work.id)
        runCurrent()

        stored.value = listOf(home, work)
        runCurrent()

        assertEquals(listOf(home), stored.value)
    }
}
