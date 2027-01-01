package dev.sebesta.dastlauncher.feature.home.modes

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.data.library.InMemoryModesStore
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.feature.home.FakeModesOverrideStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ModeDoNotDisturbTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val phone = MutableStateFlow(false)
    private val quiet = LauncherMode("quiet", "Quiet", followsDoNotDisturb = true)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `the mode follows the phone and home hears about every change`() = runTest(dispatcher) {
        val controller = controller()
        var heard = 0
        backgroundScope.launch { controller.boundaryFired.collect { heard++ } }
        controller.start()
        assertNull(controller.activeMode.value.mode)

        phone.value = true
        assertEquals("quiet", controller.activeMode.value.mode?.id)
        assertEquals(ModeActivation.DoNotDisturb, controller.activeMode.value.activation)

        phone.value = false
        assertNull(controller.activeMode.value.mode)
        assertEquals(2, heard)
    }

    @Test
    fun `do not disturb ends no mode when it turns on again`() = runTest(dispatcher) {
        phone.value = true
        val chosen = FakeModesOverrideStore(LauncherModes.NO_MODE)
        val controller = controller(chosen)
        controller.start()
        assertNull(controller.activeMode.value.mode)
        assertEquals(LauncherModes.NO_MODE, chosen.manualModeId.value)

        phone.value = false
        assertEquals(LauncherModes.NO_MODE, chosen.manualModeId.value)

        phone.value = true
        assertNull(chosen.manualModeId.value)
        assertEquals("quiet", controller.activeMode.value.mode?.id)
    }

    private fun controller(overrideStore: ModesOverrideStore = FakeModesOverrideStore()) = ModeLifecycleController(
        context = ApplicationProvider.getApplicationContext<Context>(),
        modesStore = InMemoryModesStore(listOf(quiet)),
        overrideStore = overrideStore,
        doNotDisturb = object : DoNotDisturbSource {
            override val doNotDisturbOn = phone
        },
    )
}
