package dev.sebesta.dastlauncher.feature.glance.steps

import dev.sebesta.dastlauncher.feature.glance.FakeGlanceLauncher
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GlanceStepsTest {
    private val launcher = FakeGlanceLauncher()
    private val source = FakeStepsSource(StepsAccess.Granted, DailySteps(TODAY, 6_240))
    private var today = TODAY

    private fun TestScope.steps(preferences: StepsPreferences = FakeStepsPreferences(on = true)) =
        GlanceSteps(source, preferences, launcher, backgroundScope, { today }, onChanged = {}).also {
            it.watch()
            it.resume()
            runCurrent()
        }

    @Test
    fun todaysStepsAreShownWhenTheyAreOnAndAllowed() = runTest {
        assertEquals(StepsState(available = true, on = true, count = 6_240), steps().state)
    }

    @Test
    fun nothingIsReadWhileStepsAreOff() = runTest {
        val state = steps(FakeStepsPreferences(on = false)).state

        assertEquals(StepsState(available = true, on = false, count = null), state)
        assertEquals(0, source.reads)
    }

    @Test
    fun aPhoneWithoutHealthConnectOffersNothing() = runTest {
        source.access = StepsAccess.Unavailable

        assertEquals(StepsState(), steps().state)
        assertEquals(0, source.reads)
    }

    @Test
    fun turningStepsOnAsksForAccessOnceAndShowsThemAfterwards() = runTest {
        source.access = StepsAccess.Missing
        val steps = steps(FakeStepsPreferences(on = false))
        steps.handle(GlanceEvent.StepsEnabledChanged(true))
        runCurrent()
        assertTrue(steps.permissionToAsk)
        assertFalse(steps.state.on)

        source.access = StepsAccess.Granted
        steps.handle(GlanceEvent.StepsPermissionAnswered(granted = true))
        runCurrent()

        assertFalse(steps.permissionToAsk)
        assertEquals(6_240L, steps.state.count)
    }

    @Test
    fun aDenialLeavesTheSwitchOffAndOpensNothing() = runTest {
        source.access = StepsAccess.Missing
        val steps = steps(FakeStepsPreferences(on = false))
        steps.handle(GlanceEvent.StepsEnabledChanged(true))
        steps.handle(GlanceEvent.StepsPermissionAnswered(granted = false))
        runCurrent()

        assertFalse(steps.state.on)
        assertEquals(emptyList<String>(), launcher.opened)
    }

    @Test
    fun aQuestionAndroidNoLongerShowsLeadsToTheAccessPage() = runTest {
        source.access = StepsAccess.Missing
        val steps = steps(FakeStepsPreferences(on = false))
        steps.handle(GlanceEvent.StepsEnabledChanged(true))
        steps.handle(GlanceEvent.StepsPermissionAnswered(granted = false, dialogShown = false))
        assertEquals(listOf(FakeGlanceLauncher.STEPS_ACCESS), launcher.opened)

        source.access = StepsAccess.Granted
        steps.resume()
        runCurrent()
        assertEquals(6_240L, steps.state.count)
    }

    @Test
    fun accessTakenBackInHealthConnectHidesTheSteps() = runTest {
        val steps = steps()
        source.access = StepsAccess.Missing
        steps.resume()
        runCurrent()

        assertEquals(StepsState(available = true, on = false, count = null), steps.state)
    }

    @Test
    fun yesterdaysStepsAreNotShownAfterMidnight() = runTest {
        val steps = steps()
        today = TODAY.plusDays(1)

        assertNull(steps.state.count)
    }

    @Test
    fun aFailedReadKeepsTheLastNumberOfTheDay() = runTest {
        val steps = steps()
        source.steps = null
        steps.refresh()
        runCurrent()

        assertEquals(6_240L, steps.state.count)
    }

    @Test
    fun nothingIsReadWhileHomeIsInTheBackground() = runTest {
        val steps = steps()
        val reads = source.reads
        steps.pause()
        steps.refresh()
        runCurrent()

        assertEquals(reads, source.reads)
    }

    @Test
    fun aTapOpensTheAppTheStepsComeFrom() = runTest {
        source.steps = DailySteps(TODAY, 6_240, "com.example.fitness")

        assertTrue(steps().handle(GlanceEvent.StepsTapped))
        assertEquals(listOf(FakeGlanceLauncher.STEPS), launcher.opened)
        assertEquals("com.example.fitness", launcher.stepsSource)
    }

    @Test
    fun yesterdaysAppIsNotOpenedAfterMidnight() = runTest {
        source.steps = DailySteps(TODAY, 6_240, "com.example.fitness")
        val steps = steps()
        today = TODAY.plusDays(1)

        steps.handle(GlanceEvent.StepsTapped)

        assertNull(launcher.stepsSource)
    }

    @Test
    fun theNumberIsNeverPrinted() {
        val printed = StepsState(available = true, on = true, count = 6_240).toString() + DailySteps(TODAY, 6_240)

        assertFalse("6240" in printed || "6_240" in printed)
    }

    private companion object {
        val TODAY: LocalDate = LocalDate.of(2026, 12, 22)
    }
}
