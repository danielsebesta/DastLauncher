package dev.sebesta.dastlauncher.data.library

import dev.sebesta.dastlauncher.core.model.LauncherMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ModesUnderDoNotDisturbTest {
    private val plain = LauncherMode("work", "Work")
    private val quiet = LauncherMode("quiet", "Quiet", followsDoNotDisturb = true)

    @Test
    fun `the phone is not asked while no mode follows do not disturb`() = runTest {
        val neverAsked = flow<Boolean> { error("asked for do not disturb") }

        val seen = flowOf(listOf(plain)).withDoNotDisturb(neverAsked).toList()

        assertEquals(listOf(ModesUnderDoNotDisturb(listOf(plain), doNotDisturbOn = false)), seen)
    }

    @Test
    fun `a mode that follows it arrives together with the state`() = runTest {
        val on = MutableStateFlow(true)
        val seen = mutableListOf<ModesUnderDoNotDisturb>()
        val job = launch { flowOf(listOf(quiet)).withDoNotDisturb(on).take(2).toList(seen) }
        runCurrent()

        on.value = false
        job.join()

        assertEquals(listOf(true, false), seen.map { it.doNotDisturbOn })
    }
}
