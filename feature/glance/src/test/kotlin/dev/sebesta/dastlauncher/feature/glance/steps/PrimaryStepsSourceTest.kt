package dev.sebesta.dastlauncher.feature.glance.steps

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PrimaryStepsSourceTest {
    private val counts = mutableMapOf<String, Long?>(PHONE to 9_000L, WATCH to 6_000L, FITNESS to 4_000L)
    private val counted = mutableListOf<String>()
    private val source = PrimaryStepsSource(canOpen = { it != PHONE })

    private suspend fun primary(date: LocalDate, sources: Set<String>) = source.of(date, sources) {
        counted += it
        counts[it]
    }

    @Test
    fun theAppWithTheMostStepsIsThePrimaryOne() = runTest {
        assertEquals(WATCH, primary(TODAY, setOf(FITNESS, WATCH, PHONE)))
    }

    @Test
    fun theAppsAreComparedOnceADayUntilTheyChange() = runTest {
        repeat(3) { primary(TODAY, setOf(FITNESS, WATCH)) }
        assertEquals(2, counted.size)

        primary(TODAY.plusDays(1), setOf(FITNESS, WATCH))
        assertEquals(4, counted.size)
    }

    @Test
    fun aFailedReadIsTriedAgain() = runTest {
        counts[WATCH] = null
        assertEquals(FITNESS, primary(TODAY, setOf(FITNESS, WATCH)))

        counts[WATCH] = 6_000L
        assertEquals(WATCH, primary(TODAY, setOf(FITNESS, WATCH)))
    }

    @Test
    fun aSingleAppNeedsNoSecondRead() = runTest {
        assertEquals(FITNESS, primary(TODAY, setOf(PHONE, FITNESS)))
        assertEquals(emptyList<String>(), counted)
    }

    @Test
    fun stepsCountedByThePhoneItselfHaveNoAppToOpen() = runTest {
        assertNull(primary(TODAY, setOf(PHONE)))
        assertNull(primary(TODAY, emptySet()))
    }

    private companion object {
        const val PHONE = "android"
        const val WATCH = "com.example.watch"
        const val FITNESS = "com.example.fitness"
        val TODAY: LocalDate = LocalDate.of(2026, 12, 23)
    }
}
