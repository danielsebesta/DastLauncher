package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.feature.settings.fakes.DoNotDisturbOff
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeActiveFocusMode
import dev.sebesta.dastlauncher.feature.settings.fakes.FakeModesOverrideStore
import dev.sebesta.dastlauncher.feature.settings.fakes.FixedPauseSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ModesViewModelLoadingTest {
    private val dispatcher = StandardTestDispatcher()
    private val home = LauncherMode("home", "Home")
    private val work = LauncherMode("work", "Work")
    private val focus = FakeActiveFocusMode()
    private val stored = MutableStateFlow<List<LauncherMode>?>(null)
    private val store = object : ModesStore {
        override val modes: Flow<List<LauncherMode>> = stored.filterNotNull()

        override suspend fun replaceAll(next: List<LauncherMode>): List<LauncherMode> = next.also { stored.value = it }
    }

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun aDraftSavedBeforeTheStoredModesLoadedKeepsThem() = runTest(dispatcher) {
        modesViewModel().saveMode(work)
        runCurrent()

        stored.value = listOf(home)
        runCurrent()

        assertEquals(listOf(home, work), stored.value)
    }

    @Test
    fun theLastModeSavedWithDoNotDisturbTakesItFromTheOthers() = runTest(dispatcher) {
        stored.value = listOf(home.copy(followsDoNotDisturb = true, nfcTagId = "tag-1"))

        modesViewModel().saveMode(work.copy(followsDoNotDisturb = true))
        runCurrent()

        assertEquals(
            listOf(home.copy(nfcTagId = "tag-1"), work.copy(followsDoNotDisturb = true)),
            stored.value,
        )
    }

    @Test
    fun aModeDeletedBeforeTheStoredModesLoadedIsTheOnlyOneGone() = runTest(dispatcher) {
        modesViewModel().deleteMode(work.id)
        runCurrent()

        stored.value = listOf(home, work)
        runCurrent()

        assertEquals(listOf(home), stored.value)
    }

    @Test
    fun choosingAutomaticEndsTheTagModeEvenWhenNoModeIsPinned() = runTest(dispatcher) {
        stored.value = listOf(home, work)
        focus.tagModeId.value = home.id

        modesViewModel().chooseMode(work.id)
        runCurrent()
        assertEquals(home.id, focus.tagModeId.value)

        modesViewModel().chooseMode(null)
        runCurrent()
        assertNull(focus.tagModeId.value)
    }

    private fun modesViewModel() = ModesViewModel(
        store,
        FakeModesOverrideStore(),
        focus,
        DoNotDisturbOff,
        FixedPauseSettings,
    )
}
